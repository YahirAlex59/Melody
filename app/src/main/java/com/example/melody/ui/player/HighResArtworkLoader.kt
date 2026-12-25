package com.example.melody.ui.player

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal fun listArtworkMemoryCacheKey(albumArtUri: String, thumbnailPx: Int): String =
    "list_thumb_${albumArtUri}_${thumbnailPx}"

internal fun playerArtworkHiResMemoryCacheKey(songId: Long, targetPx: Int): String =
    "player_artwork_hires_${songId}_${targetPx}"

internal fun playerArtworkUriMemoryCacheKey(songId: Long, targetPx: Int): String =
    "player_artwork_uri_${songId}_${targetPx}"

internal sealed interface HighResArtworkSource {
    class EmbeddedBytes(val bytes: ByteArray) : HighResArtworkSource
    class LoadedBitmap(val bitmap: Bitmap) : HighResArtworkSource
    data object None : HighResArtworkSource
}

internal object HighResArtworkLoader {
    private val cache = LruCache<Long, HighResArtworkSource>(8)

    fun peekCached(songId: Long): HighResArtworkSource? = cache.get(songId)

    suspend fun loadForSong(
        context: Context,
        songId: Long,
        contentUri: String
    ): HighResArtworkSource = withContext(Dispatchers.IO) {
        cache.get(songId)?.let { return@withContext it }

        val uri = runCatching { Uri.parse(contentUri) }.getOrNull()
        if (uri == null) {
            cache.put(songId, HighResArtworkSource.None)
            return@withContext HighResArtworkSource.None
        }

        // Prioridad 1: bytes originales de la carátula embebida vía MediaMetadataRetriever.
        // No se usa .use {} porque AutoCloseable en MediaMetadataRetriever requiere API 29+ y minSdk = 24.
        val embeddedBytes = extractEmbeddedPicture(context, uri)
        if (embeddedBytes != null && embeddedBytes.isNotEmpty()) {
            val source = HighResArtworkSource.EmbeddedBytes(embeddedBytes)
            cache.put(songId, source)
            return@withContext source
        }

        // Prioridad 2 (API 29+): miniatura de alta resolución vía ContentResolver.loadThumbnail.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val thumbnail = runCatching {
                context.contentResolver.loadThumbnail(uri, Size(1024, 1024), null)
            }.getOrNull()
            if (thumbnail != null && thumbnail.width > 0 && thumbnail.height > 0) {
                val source = HighResArtworkSource.LoadedBitmap(thumbnail)
                cache.put(songId, source)
                return@withContext source
            }
        }

        // Prioridad 3: fallback al albumArtUri de MediaStore gestionado por el llamador.
        cache.put(songId, HighResArtworkSource.None)
        HighResArtworkSource.None
    }

    private fun extractEmbeddedPicture(context: Context, uri: Uri): ByteArray? {
        val retriever = MediaMetadataRetriever()
        return try {
            val fromUri = runCatching {
                retriever.setDataSource(context, uri)
                retriever.embeddedPicture
            }.getOrNull()
            if (fromUri != null && fromUri.isNotEmpty()) {
                fromUri
            } else {
                val afd = runCatching {
                    context.contentResolver.openAssetFileDescriptor(uri, "r")
                }.getOrNull()
                if (afd != null) {
                    try {
                        runCatching {
                            retriever.setDataSource(afd.fileDescriptor)
                            retriever.embeddedPicture
                        }.getOrNull()
                    } finally {
                        runCatching { afd.close() }
                    }
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }
}
