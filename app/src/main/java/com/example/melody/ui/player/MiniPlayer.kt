package com.example.melody.ui.player

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.example.melody.domain.model.Song
import com.example.melody.domain.model.SongItemSize
import com.example.melody.ui.library.SongArtwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

internal val DefaultMiniPlayerBackground = Color(0xFF1B2A34)
internal val MiniPlayerDarkMixTarget = Color(0xFF141C22)
private val miniPlayerColorCache = LruCache<String, Color>(64)

@Immutable
internal data class MiniPlayerMetrics(
    val artworkSize: Dp,
    val artworkCornerRadius: Dp,
    val startPadding: Dp,
    val endPadding: Dp,
    val verticalPadding: Dp,
    val contentHeight: Dp,
    val artworkTextSpacing: Dp,
    val titleArtistSpacing: Dp,
    val modeButtonSize: Dp,
    val modeIconSize: Dp,
    val playButtonSize: Dp,
    val playIconSize: Dp
)

internal fun miniPlayerMetricsFor(songItemSize: SongItemSize): MiniPlayerMetrics =
    when (songItemSize) {
        SongItemSize.LARGE -> MiniPlayerMetrics(
            artworkSize = 60.dp,
            artworkCornerRadius = 12.dp,
            startPadding = 16.dp,
            endPadding = 14.dp,
            verticalPadding = 10.dp,
            contentHeight = 80.dp, // 10.dp + 60.dp + 10.dp
            artworkTextSpacing = 14.dp,
            titleArtistSpacing = 3.dp,
            modeButtonSize = 42.dp,
            modeIconSize = 24.dp,
            playButtonSize = 46.dp,
            playIconSize = 24.dp
        )

        SongItemSize.COMPACT -> MiniPlayerMetrics(
            artworkSize = 48.dp,
            artworkCornerRadius = 8.dp,
            startPadding = 16.dp,
            endPadding = 14.dp,
            verticalPadding = 10.dp,
            contentHeight = 68.dp, // 10.dp + 48.dp + 10.dp
            artworkTextSpacing = 12.dp,
            titleArtistSpacing = 2.dp,
            modeButtonSize = 40.dp,
            modeIconSize = 22.dp,
            playButtonSize = 42.dp,
            playIconSize = 22.dp
        )
    }

internal suspend fun extractMiniPlayerColor(
    context: Context,
    songId: Long,
    contentUri: String,
    albumArtUri: String?
): Color = withContext(Dispatchers.IO) {
    val cacheKey = "${songId}_${albumArtUri.orEmpty()}"
    miniPlayerColorCache.get(cacheKey)?.let { return@withContext it }

    val fromAlbumArt = decodeDownsampledBitmapFromUri(context, albumArtUri)
    val extracted = if (fromAlbumArt != null) {
        try {
            computeDominantDarkColor(fromAlbumArt)
        } finally {
            fromAlbumArt.recycle()
        }
    } else {
        when (val source = HighResArtworkLoader.loadForSong(context, songId, contentUri)) {
            is HighResArtworkSource.EmbeddedBytes -> {
                val bitmap = decodeDownsampledBitmapFromBytes(source.bytes)
                if (bitmap != null) {
                    try {
                        computeDominantDarkColor(bitmap)
                    } finally {
                        bitmap.recycle()
                    }
                } else {
                    DefaultMiniPlayerBackground
                }
            }

            is HighResArtworkSource.LoadedBitmap -> {
                val scaled = runCatching {
                    Bitmap.createScaledBitmap(source.bitmap, 32, 32, false)
                }.getOrNull()
                if (scaled != null) {
                    try {
                        computeDominantDarkColor(scaled)
                    } finally {
                        // Nunca reciclar source.bitmap porque sigue cacheado en HighResArtworkLoader
                        if (scaled !== source.bitmap) {
                            scaled.recycle()
                        }
                    }
                } else {
                    DefaultMiniPlayerBackground
                }
            }

            HighResArtworkSource.None -> DefaultMiniPlayerBackground
        }
    }

    miniPlayerColorCache.put(cacheKey, extracted)
    extracted
}

private fun decodeDownsampledBitmapFromUri(context: Context, albumArtUri: String?): Bitmap? {
    if (albumArtUri.isNullOrBlank()) return null
    val resolver = context.contentResolver
    val uri = runCatching { Uri.parse(albumArtUri) }.getOrNull() ?: return null
    return try {
        val boundsOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }

        val rawW = boundsOptions.outWidth
        val rawH = boundsOptions.outHeight
        if (rawW <= 0 || rawH <= 0) return null

        val targetSize = 32
        var sampleSize = 1
        while (min(rawW / sampleSize, rawH / sampleSize) > targetSize * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        }
    } catch (_: Exception) {
        null
    }
}

private fun decodeDownsampledBitmapFromBytes(bytes: ByteArray): Bitmap? {
    if (bytes.isEmpty()) return null
    return try {
        val boundsOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOptions)

        val rawW = boundsOptions.outWidth
        val rawH = boundsOptions.outHeight
        if (rawW <= 0 || rawH <= 0) return null

        val targetSize = 32
        var sampleSize = 1
        while (min(rawW / sampleSize, rawH / sampleSize) > targetSize * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions)
    } catch (_: Exception) {
        null
    }
}

private fun computeDominantDarkColor(bitmap: Bitmap): Color {
    val width = bitmap.width
    val height = bitmap.height
    if (width <= 0 || height <= 0) return DefaultMiniPlayerBackground

    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

    val hsv = FloatArray(3)
    var weightedR = 0f
    var weightedG = 0f
    var weightedB = 0f
    var totalWeight = 0f

    var fallbackR = 0f
    var fallbackG = 0f
    var fallbackB = 0f
    var fallbackCount = 0

    for (pixel in pixels) {
        val r = android.graphics.Color.red(pixel)
        val g = android.graphics.Color.green(pixel)
        val b = android.graphics.Color.blue(pixel)

        fallbackR += r
        fallbackG += g
        fallbackB += b
        fallbackCount++

        android.graphics.Color.RGBToHSV(r, g, b, hsv)
        val saturation = hsv[1]
        val value = hsv[2]

        if (value in 0.14f..0.92f) {
            val weight = 0.25f + (saturation * saturation * 2.5f)
            weightedR += r * weight
            weightedG += g * weight
            weightedB += b * weight
            totalWeight += weight
        }
    }

    val avgR: Int
    val avgG: Int
    val avgB: Int
    if (totalWeight > 0f) {
        avgR = (weightedR / totalWeight).toInt().coerceIn(0, 255)
        avgG = (weightedG / totalWeight).toInt().coerceIn(0, 255)
        avgB = (weightedB / totalWeight).toInt().coerceIn(0, 255)
    } else if (fallbackCount > 0) {
        avgR = (fallbackR / fallbackCount).toInt().coerceIn(0, 255)
        avgG = (fallbackG / fallbackCount).toInt().coerceIn(0, 255)
        avgB = (fallbackB / fallbackCount).toInt().coerceIn(0, 255)
    } else {
        return DefaultMiniPlayerBackground
    }

    android.graphics.Color.RGBToHSV(avgR, avgG, avgB, hsv)
    hsv[1] = hsv[1].coerceIn(0f, 0.75f)
    hsv[2] = hsv[2].coerceIn(0.20f, 0.62f)
    val tinted = Color(android.graphics.Color.HSVToColor(hsv))
    return lerp(tinted, MiniPlayerDarkMixTarget, 0.56f)
}

@Composable
internal fun MiniPlayerControlsRow(
    currentSong: Song,
    isPlaying: Boolean,
    shuffleModeEnabled: Boolean,
    repeatMode: Int,
    currentPosition: Long,
    duration: Long,
    onTogglePlayPause: () -> Unit,
    onCyclePlaybackMode: () -> Unit,
    songItemSize: SongItemSize = SongItemSize.LARGE,
    showArtwork: Boolean = true,
    textTranslationX: Float = 0f,
    modifier: Modifier = Modifier
) {
    val metrics = miniPlayerMetricsFor(songItemSize)
    val isLarge = songItemSize == SongItemSize.LARGE
    val titleStyle = if (isLarge) {
        MaterialTheme.typography.bodyLarge.copy(fontSize = 16.5.sp)
    } else {
        MaterialTheme.typography.bodyMedium
    }
    val artistStyle = if (isLarge) {
        MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp)
    } else {
        MaterialTheme.typography.bodySmall
    }

    val progress = if (duration > 0L) {
        (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val modeIcon = when {
        shuffleModeEnabled -> Icons.Default.Shuffle
        repeatMode == Player.REPEAT_MODE_ONE -> Icons.Default.RepeatOne
        else -> Icons.Default.Repeat
    }
    val modeDescription = when {
        shuffleModeEnabled -> "Modo aleatorio"
        repeatMode == Player.REPEAT_MODE_ONE -> "Repetir una canción"
        else -> "Repetir todo"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(metrics.contentHeight)
            .padding(
                start = metrics.startPadding,
                end = metrics.endPadding,
                top = metrics.verticalPadding,
                bottom = metrics.verticalPadding
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer { translationX = textTranslationX },
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showArtwork) {
                SongArtwork(
                    albumArtUri = currentSong.albumArtUri,
                    showEqualizerOverlay = false,
                    isPlaying = false,
                    cornerRadius = metrics.artworkCornerRadius,
                    placeholderIconSize = if (isLarge) 28.dp else 24.dp,
                    thumbnailSize = metrics.artworkSize,
                    modifier = Modifier.size(metrics.artworkSize)
                )
            } else {
                // Espacio reservado para la carátula compartida con Morph
                Spacer(modifier = Modifier.size(metrics.artworkSize))
            }

            Spacer(modifier = Modifier.width(metrics.artworkTextSpacing))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = currentSong.title,
                    style = titleStyle,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(metrics.titleArtistSpacing))
                Text(
                    text = currentSong.artist,
                    style = artistStyle,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = onCyclePlaybackMode,
            modifier = Modifier.size(metrics.modeButtonSize)
        ) {
            Icon(
                imageVector = modeIcon,
                contentDescription = modeDescription,
                tint = Color.White.copy(alpha = 0.88f),
                modifier = Modifier.size(metrics.modeIconSize)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        Box(
            modifier = Modifier
                .size(metrics.playButtonSize)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.28f))
                .clickable(onClick = onTogglePlayPause),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 2.5.dp.toPx()
                val halfStroke = strokeWidth / 2f
                val arcSize = Size(
                    width = max(0f, size.width - strokeWidth),
                    height = max(0f, size.height - strokeWidth)
                )
                val topLeft = Offset(halfStroke, halfStroke)

                drawArc(
                    color = Color.White.copy(alpha = 0.22f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )

                if (progress > 0f) {
                    drawArc(
                        color = Color.White,
                        startAngle = -90f,
                        sweepAngle = progress * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                tint = Color.White,
                modifier = Modifier.size(metrics.playIconSize)
            )
        }
    }
}

@Composable
fun MiniPlayer(
    currentSong: Song,
    isPlaying: Boolean,
    shuffleModeEnabled: Boolean,
    repeatMode: Int,
    currentPosition: Long,
    duration: Long,
    onTogglePlayPause: () -> Unit,
    onCyclePlaybackMode: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onExpand: () -> Unit,
    songItemSize: SongItemSize = SongItemSize.LARGE,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 72.dp.toPx() }
    val maxVisualOffsetPx = with(density) { 42.dp.toPx() }

    val targetBgColor by produceState(
        initialValue = DefaultMiniPlayerBackground,
        key1 = currentSong.id,
        key2 = currentSong.albumArtUri
    ) {
        value = extractMiniPlayerColor(
            context = context,
            songId = currentSong.id,
            contentUri = currentSong.contentUri,
            albumArtUri = currentSong.albumArtUri
        )
    }

    val animatedBgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = tween(durationMillis = 450),
        label = "mini_player_bg"
    )

    val currentOnSkipNext by rememberUpdatedState(onSkipNext)
    val currentOnSkipPrevious by rememberUpdatedState(onSkipPrevious)
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    val animatedDragOffset by animateFloatAsState(
        targetValue = dragOffsetX,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
        label = "mini_player_swipe"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(swipeThresholdPx) {
                detectHorizontalDragGestures(
                    onDragStart = { dragOffsetX = 0f },
                    onDragCancel = { dragOffsetX = 0f },
                    onDragEnd = {
                        val finalOffset = dragOffsetX
                        dragOffsetX = 0f
                        when {
                            finalOffset < -swipeThresholdPx -> currentOnSkipNext()
                            finalOffset > swipeThresholdPx -> currentOnSkipPrevious()
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        dragOffsetX = (dragOffsetX + dragAmount)
                            .coerceIn(-maxVisualOffsetPx * 2.2f, maxVisualOffsetPx * 2.2f)
                    }
                )
            }
            .clickable(onClick = onExpand),
        shape = RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomStart = 0.dp,
            bottomEnd = 0.dp
        ),
        color = animatedBgColor,
        shadowElevation = 10.dp
    ) {
        MiniPlayerControlsRow(
            currentSong = currentSong,
            isPlaying = isPlaying,
            shuffleModeEnabled = shuffleModeEnabled,
            repeatMode = repeatMode,
            currentPosition = currentPosition,
            duration = duration,
            onTogglePlayPause = onTogglePlayPause,
            onCyclePlaybackMode = onCyclePlaybackMode,
            songItemSize = songItemSize,
            showArtwork = true,
            textTranslationX = animatedDragOffset.coerceIn(-maxVisualOffsetPx, maxVisualOffsetPx),
            modifier = Modifier.navigationBarsPadding()
        )
    }
}
