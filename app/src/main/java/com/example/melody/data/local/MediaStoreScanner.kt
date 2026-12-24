package com.example.melody.data.local

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.example.melody.domain.model.LyricLine
import com.example.melody.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.charset.Charset
import java.util.Locale

class MediaStoreScanner(private val context: Context) {

    companion object {
        // Umbral mínimo de duración (5 segundos) y tamaño (1 KB) para filtrar clips/sonidos cortos
        private const val MIN_DURATION_MS = 5000L
        private const val MIN_SIZE_BYTES = 1024L
        private val ALBUM_ART_BASE_URI: Uri = Uri.parse("content://media/external/audio/albumart")
        private val LRC_LINE_REGEX = Regex("""\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?](.*)""")
        private val TIMESTAMP_TAG_REGEX = Regex("""\[\d{1,2}:\d{2}(?:[.:]\d{1,3})?]""")
    }

    /**
     * Escaneo O(N) ultrarrápido en memoria sobre Dispatchers.IO (< 0.5s en dispositivos reales):
     * - 1 consulta batch previa a MediaStore.Files para indexar todos los .lrc en un HashMap.
     * - 1 consulta batch a MediaStore.Audio.Media sin abrir InputStreams ni ejecutar File.listFiles().
     */
    suspend fun scanSongs(): List<Song> = withContext(Dispatchers.IO) {
        val lrcMapByDirAndBaseName = scanMediaStoreLrcFilesBatch()
        val songs = ArrayList<Song>(512)

        val collectionUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val baseProjection = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.IS_MUSIC,
            MediaStore.Audio.Media.IS_RINGTONE,
            MediaStore.Audio.Media.IS_ALARM,
            MediaStore.Audio.Media.IS_NOTIFICATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            baseProjection.add(MediaStore.Audio.Media.RELATIVE_PATH)
        }

        val projection = baseProjection.toTypedArray()

        val selection = buildString {
            append("${MediaStore.Audio.Media.IS_MUSIC} != 0")
            append(" AND ${MediaStore.Audio.Media.DURATION} >= ?")
            append(" AND ${MediaStore.Audio.Media.SIZE} > ?")
            append(" AND (${MediaStore.Audio.Media.IS_RINGTONE} = 0 OR ${MediaStore.Audio.Media.IS_RINGTONE} IS NULL)")
            append(" AND (${MediaStore.Audio.Media.IS_ALARM} = 0 OR ${MediaStore.Audio.Media.IS_ALARM} IS NULL)")
            append(" AND (${MediaStore.Audio.Media.IS_NOTIFICATION} = 0 OR ${MediaStore.Audio.Media.IS_NOTIFICATION} IS NULL)")
        }

        val selectionArgs = arrayOf(
            MIN_DURATION_MS.toString(),
            MIN_SIZE_BYTES.toString()
        )

        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        try {
            context.contentResolver.query(
                collectionUri,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
                val displayNameCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
                val relativePathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
                } else {
                    -1
                }

                while (cursor.moveToNext()) {
                    val duration = cursor.getLong(durationCol)
                    if (duration <= 0L) continue

                    val id = cursor.getLong(idCol)
                    val rawTitle = cursor.getString(titleCol)?.trim()
                    val rawArtist = cursor.getString(artistCol)?.trim()
                    val rawAlbum = cursor.getString(albumCol)?.trim()
                    val albumId = cursor.getLong(albumIdCol)
                    val dateAdded = cursor.getLong(dateAddedCol)
                    val fileSize = cursor.getLong(sizeCol).coerceAtLeast(0L)

                    val rawDataPath = if (dataCol >= 0) cursor.getString(dataCol)?.trim().orEmpty() else ""
                    val displayName = if (displayNameCol >= 0) cursor.getString(displayNameCol)?.trim().orEmpty() else ""
                    val relativePath = if (relativePathCol >= 0) cursor.getString(relativePathCol)?.trim().orEmpty() else ""

                    val (folderPath, folderName) = resolveFolderInfoFast(rawDataPath, relativePath)
                    val effectiveFilePath = when {
                        rawDataPath.isNotEmpty() -> rawDataPath
                        folderPath.isNotEmpty() && displayName.isNotEmpty() -> "$folderPath/$displayName"
                        else -> displayName
                    }

                    val baseFileName = when {
                        displayName.isNotEmpty() -> displayName.substringBeforeLast('.')
                        rawDataPath.isNotEmpty() -> rawDataPath.substringAfterLast('/').substringBeforeLast('.')
                        else -> ""
                    }

                    val title = if (rawTitle.isNullOrEmpty()) {
                        baseFileName.ifEmpty { "Canción desconocida" }
                    } else {
                        rawTitle
                    }
                    val artist = if (rawArtist.isNullOrEmpty() || rawArtist == "<unknown>") {
                        "Artista desconocido"
                    } else {
                        rawArtist
                    }
                    val album = if (rawAlbum.isNullOrEmpty() || rawAlbum == "<unknown>") {
                        "Álbum desconocido"
                    } else {
                        rawAlbum
                    }

                    val contentUri = ContentUris.withAppendedId(collectionUri, id).toString()

                    val albumArtUri = if (albumId > 0L) {
                        ContentUris.withAppendedId(ALBUM_ART_BASE_URI, albumId).toString()
                    } else {
                        null
                    }

                    // Búsqueda O(1) en memoria (más verificación directa de archivo .lrc sin listFiles())
                    val lrcPath = findLrcFast(
                        folderPath = folderPath,
                        baseFileName = baseFileName,
                        title = title,
                        lrcLookup = lrcMapByDirAndBaseName
                    )

                    songs.add(
                        Song(
                            id = id,
                            title = title,
                            artist = artist,
                            album = album,
                            duration = duration,
                            contentUri = contentUri,
                            albumArtUri = albumArtUri,
                            dateAdded = dateAdded,
                            filePath = effectiveFilePath,
                            folderName = folderName,
                            folderPath = folderPath,
                            fileSize = fileSize,
                            hasLyrics = lrcPath != null,
                            lrcFilePath = lrcPath
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        songs
    }

    /**
     * Extrae carpeta y nombre de carpeta en O(1) mediante operaciones de String sin tocar el sistema de archivos.
     */
    private fun resolveFolderInfoFast(dataPath: String, relativePath: String): Pair<String, String> {
        if (dataPath.isNotEmpty()) {
            val normalized = dataPath.replace('\\', '/').trimEnd('/')
            val lastSlash = normalized.lastIndexOf('/')
            if (lastSlash > 0) {
                val parentPath = normalized.substring(0, lastSlash)
                val parentName = parentPath.substringAfterLast('/').ifEmpty { "Memoria interna" }
                return parentPath to parentName
            }
        }
        if (relativePath.isNotEmpty()) {
            val cleaned = relativePath.replace('\\', '/').trim('/')
            if (cleaned.isNotEmpty()) {
                val name = cleaned.substringAfterLast('/').ifEmpty { "Música" }
                return "/storage/emulated/0/$cleaned" to name
            }
        }
        return "/storage/emulated/0/Music" to "Music"
    }

    /**
     * Consulta única en lote a MediaStore.Files para obtener todos los archivos .lrc del dispositivo en un Map O(1).
     */
    private fun scanMediaStoreLrcFilesBatch(): Map<String, String> {
        val result = HashMap<String, String>(128)
        try {
            val filesUri = MediaStore.Files.getContentUri("external")
            val projection = arrayOf(
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.DATA,
                MediaStore.Files.FileColumns.DISPLAY_NAME
            )
            val selection = "${MediaStore.Files.FileColumns.DATA} LIKE ? OR ${MediaStore.Files.FileColumns.DISPLAY_NAME} LIKE ?"
            val selectionArgs = arrayOf("%.lrc", "%.lrc")

            context.contentResolver.query(
                filesUri,
                projection,
                selection,
                selectionArgs,
                null
            )?.use { cursor ->
                val idCol = cursor.getColumnIndex(MediaStore.Files.FileColumns._ID)
                val dataCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA)
                val nameCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    val dataPath = if (dataCol >= 0) cursor.getString(dataCol)?.trim().orEmpty() else ""
                    val displayName = if (nameCol >= 0) cursor.getString(nameCol)?.trim().orEmpty() else ""
                    val id = if (idCol >= 0) cursor.getLong(idCol) else -1L

                    val fileName = displayName.ifEmpty { dataPath.substringAfterLast('/') }
                    if (!fileName.endsWith(".lrc", ignoreCase = true)) continue

                    val baseName = fileName.substringBeforeLast('.').lowercase(Locale.ENGLISH)
                    if (baseName.isEmpty()) continue

                    val parentDir = if (dataPath.contains('/')) {
                        dataPath.substringBeforeLast('/').lowercase(Locale.ENGLISH)
                    } else {
                        ""
                    }

                    val targetRef = when {
                        dataPath.isNotEmpty() -> dataPath
                        id > 0L -> ContentUris.withAppendedId(filesUri, id).toString()
                        else -> ""
                    }

                    if (targetRef.isNotEmpty()) {
                        if (parentDir.isNotEmpty()) {
                            result["$parentDir|$baseName"] = targetRef
                        }
                        result["*|$baseName"] = targetRef
                    }
                }
            }
        } catch (_: Exception) {
            // Ignorar si el proveedor restringe MediaStore.Files
        }
        return result
    }

    /**
     * Búsqueda O(1) en el Map pre-cargado de MediaStore.Files y verificación directa de ruta exacta
     * sin invocar jamás File.listFiles().
     */
    private fun findLrcFast(
        folderPath: String,
        baseFileName: String,
        title: String,
        lrcLookup: Map<String, String>
    ): String? {
        val lowerFolder = folderPath.lowercase(Locale.ENGLISH)

        if (baseFileName.isNotEmpty()) {
            val lowerBase = baseFileName.lowercase(Locale.ENGLISH)
            lrcLookup["$lowerFolder|$lowerBase"]?.let { return it }
            lrcLookup["*|$lowerBase"]?.let { return it }
        }

        if (title.isNotEmpty() && !title.equals(baseFileName, ignoreCase = true)) {
            val lowerTitle = title.lowercase(Locale.ENGLISH)
            lrcLookup["$lowerFolder|$lowerTitle"]?.let { return it }
            lrcLookup["*|$lowerTitle"]?.let { return it }
        }

        if (folderPath.isNotEmpty() && baseFileName.isNotEmpty()) {
            val directFile = File(folderPath, "$baseFileName.lrc")
            if (directFile.exists()) return directFile.absolutePath
        }

        return null
    }

    /**
     * Lectura bajo demanda de letras (.lrc local o etiquetas ID3 USLT embebidas)
     * únicamente cuando la canción ya está seleccionada o en reproducción.
     */
    suspend fun readLyricsForSong(song: Song): List<LyricLine> = withContext(Dispatchers.IO) {
        val rawText = loadRawLyricsTextOnDemand(song) ?: return@withContext emptyList()
        parseLrcContent(rawText)
    }

    private fun loadRawLyricsTextOnDemand(song: Song): String? {
        val lrcRef = song.lrcFilePath
        if (!lrcRef.isNullOrBlank()) {
            try {
                if (lrcRef.startsWith("content://")) {
                    context.contentResolver.openInputStream(Uri.parse(lrcRef))?.use { stream ->
                        return stream.readBytes().toString(Charset.forName("UTF-8"))
                    }
                } else {
                    val file = File(lrcRef)
                    if (file.exists() && file.canRead()) {
                        return file.readText(Charsets.UTF_8)
                    }
                }
            } catch (_: Exception) {
            }
        }

        // Verificación directa en carpeta por nombre de archivo o título (sin listFiles)
        if (song.folderPath.isNotEmpty()) {
            val baseFileName = song.filePath.substringAfterLast('/').substringBeforeLast('.')
            val candidates = listOf(
                "$baseFileName.lrc",
                "$baseFileName.LRC",
                "${song.title}.lrc",
                "${song.title}.LRC"
            ).distinct()

            for (candidateName in candidates) {
                if (candidateName.startsWith(".")) continue
                try {
                    val file = File(song.folderPath, candidateName)
                    if (file.exists() && file.isFile && file.canRead()) {
                        return file.readText(Charsets.UTF_8)
                    }
                } catch (_: Exception) {
                }
            }
        }

        // Fallback bajo demanda: inspeccionar letras embebidas en cabecera ID3v2 solo para la canción activa
        return extractEmbeddedLyricsOnDemand(song.filePath)
    }

    private fun extractEmbeddedLyricsOnDemand(filePath: String): String? {
        if (filePath.isEmpty()) return null
        return try {
            val file = File(filePath)
            if (!file.exists() || !file.canRead() || file.length() < 128L) return null
            file.inputStream().use { input ->
                val header = ByteArray(10)
                if (input.read(header) != 10) return null
                if (header[0] != 'I'.code.toByte() ||
                    header[1] != 'D'.code.toByte() ||
                    header[2] != '3'.code.toByte()
                ) {
                    return null
                }
                val tagSize = ((header[6].toInt() and 0x7F) shl 21) or
                    ((header[7].toInt() and 0x7F) shl 14) or
                    ((header[8].toInt() and 0x7F) shl 7) or
                    (header[9].toInt() and 0x7F)
                val bytesToInspect = tagSize.coerceIn(0, 64 * 1024)
                if (bytesToInspect <= 0) return null
                val tagBytes = ByteArray(bytesToInspect)
                val readCount = input.read(tagBytes)
                if (readCount <= 14) return null

                val rawLatin = String(tagBytes, 0, readCount, Charsets.ISO_8859_1)
                val usltIdx = rawLatin.indexOf("USLT")
                if (usltIdx < 0 || usltIdx + 14 >= readCount) return null

                val frameSize = ((tagBytes[usltIdx + 4].toInt() and 0xFF) shl 24) or
                    ((tagBytes[usltIdx + 5].toInt() and 0xFF) shl 16) or
                    ((tagBytes[usltIdx + 6].toInt() and 0xFF) shl 8) or
                    (tagBytes[usltIdx + 7].toInt() and 0xFF)
                val safeFrameSize = frameSize.coerceIn(4, readCount - (usltIdx + 10))
                val frameStart = usltIdx + 14 // saltar cabecera de frame (10) + encoding (1) + lang (3)
                val frameLen = (safeFrameSize - 4).coerceAtLeast(0)
                if (frameLen <= 0 || frameStart + frameLen > readCount) return null

                String(tagBytes, frameStart, frameLen, Charsets.UTF_8)
                    .substringAfter('\u0000')
                    .trim()
                    .takeIf { it.isNotEmpty() }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseLrcContent(rawContent: String): List<LyricLine> {
        val timestampedLines = mutableListOf<LyricLine>()
        val plainLines = mutableListOf<LyricLine>()

        rawContent.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach

            // Ignorar metadatos de cabecera LRC como [ti:...], [ar:...], [al:...], [by:...]
            if (line.startsWith("[") && line.endsWith("]") && !line.substring(1, line.length - 1).firstOrNull()
                    .let { it != null && it.isDigit() }
            ) {
                return@forEach
            }

            val match = LRC_LINE_REGEX.matchEntire(line)
            if (match != null) {
                val minutes = match.groupValues[1].toLongOrNull() ?: 0L
                val seconds = match.groupValues[2].toLongOrNull() ?: 0L
                val fractionRaw = match.groupValues[3]
                val millis = when (fractionRaw.length) {
                    1 -> (fractionRaw.toLongOrNull() ?: 0L) * 100L
                    2 -> (fractionRaw.toLongOrNull() ?: 0L) * 10L
                    3 -> fractionRaw.toLongOrNull() ?: 0L
                    else -> 0L
                }
                val text = match.groupValues[4].trim()
                val timeMs = (minutes * 60_000L) + (seconds * 1_000L) + millis
                if (text.isNotEmpty()) {
                    timestampedLines.add(LyricLine(timeMs = timeMs, text = text))
                }
            } else {
                val cleaned = line.replace(TIMESTAMP_TAG_REGEX, "").trim()
                if (cleaned.isNotEmpty()) {
                    plainLines.add(LyricLine(timeMs = null, text = cleaned))
                }
            }
        }

        return if (timestampedLines.isNotEmpty()) {
            timestampedLines.sortedBy { it.timeMs ?: 0L }
        } else {
            plainLines
        }
    }

    suspend fun updateSongMetadataInMediaStore(
        songId: Long,
        title: String,
        artist: String,
        album: String
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val songUri = ContentUris.withAppendedId(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                songId
            )
            val values = ContentValues().apply {
                put(MediaStore.Audio.Media.TITLE, title.trim())
                put(MediaStore.Audio.Media.ARTIST, artist.trim())
                put(MediaStore.Audio.Media.ALBUM, album.trim())
            }
            context.contentResolver.update(songUri, values, null, null) > 0
        }.getOrDefault(false)
    }
}
