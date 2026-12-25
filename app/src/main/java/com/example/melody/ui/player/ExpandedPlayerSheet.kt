package com.example.melody.ui.player

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Nightlife
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.media3.common.Player
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.melody.domain.model.EqualizerPreset
import com.example.melody.domain.model.EqualizerUiState
import com.example.melody.domain.model.LyricLine
import com.example.melody.domain.model.SleepTimerOption
import com.example.melody.domain.model.Song
import com.example.melody.domain.model.VisualizerStyle
import com.example.melody.ui.library.AddToPlaylistDialog
import com.example.melody.ui.library.MediaInfoEditDialog
import com.example.melody.ui.library.SongArtwork
import com.example.melody.ui.library.shareSongAudio
import com.example.melody.ui.theme.LarkBlueAccent
import com.example.melody.ui.theme.LarkMiniPlayerGreen
import com.example.melody.ui.theme.LarkSurfaceDark
import com.example.melody.ui.theme.LarkSurfaceElevated
import com.example.melody.ui.theme.LarkTextSecondary
import com.example.melody.ui.viewmodel.PlayerUiState
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class ExpandedPlayerViewMode {
    ARTWORK,
    LYRICS
}

private data class QueueRowEntry(
    val stableKey: String,
    val song: Song
)

@Immutable
private data class ArtworkRect(
    val xPx: Float,
    val yPx: Float,
    val sizePx: Float
)

private val PLAYBACK_SPEED_OPTIONS = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
private val PlayerTransportCream = Color(0xFFF5F3EE)
private val PlayerMoreSheetBg = Color(0xFF1A2229)

private enum class MiniPlayerDragAxis {
    UNDECIDED,
    HORIZONTAL,
    VERTICAL
}

/**
 * Contenedor unificado con transición continua tipo Morph (toque y arrastre vertical 1:1)
 * entre el Mini-Reproductor colapsado (expandProgress = 0f) y el Reproductor Expandido
 * minimalista estilo Lark Player (1f).
 */
@Composable
fun ExpandablePlayerContainer(
    uiState: PlayerUiState,
    onTogglePlayPause: () -> Unit,
    onCyclePlaybackMode: () -> Unit,
    onSetPlaybackModeRepeatOne: () -> Unit,
    onSetPlaybackModeRepeatAll: () -> Unit,
    onSetPlaybackModeShuffle: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onClearQueueExceptCurrent: () -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onSetSleepTimer: (SleepTimerOption) -> Unit,
    onSetVisualizerStyle: (VisualizerStyle) -> Unit,
    onSetEqualizerEnabled: (Boolean) -> Unit,
    onSelectEqualizerPreset: (EqualizerPreset) -> Unit,
    onSetEqualizerBandLevel: (Int, Int) -> Unit,
    onSetBassBoostStrength: (Int) -> Unit,
    onResetEqualizer: () -> Unit,
    onAddSongToPlaylist: (Long, Long) -> Unit,
    onCreatePlaylistAndAddSong: (String, Long) -> Unit,
    onSaveSongMetadata: (Long, String, String, String) -> Unit,
    onResetSongMetadata: (Long) -> Unit,
    onHideSong: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentSong = uiState.currentSong ?: return
    val context = LocalContext.current
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

    val expandProgress = remember { Animatable(0f) }
    val eqProgress = remember { Animatable(0f) }
    val queueProgress = remember { Animatable(0f) }
    var viewMode by remember { mutableStateOf(ExpandedPlayerViewMode.ARTWORK) }
    var isDraggingSlider by remember { mutableStateOf(false) }
    var sliderDragPosition by remember { mutableFloatStateOf(0f) }

    var showMoreSheet by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showVisualizerDialog by remember { mutableStateOf(false) }
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    var horizontalDragOffset by remember { mutableFloatStateOf(0f) }
    val animatedHorizontalDragOffset by animateFloatAsState(
        targetValue = horizontalDragOffset,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
        label = "mini_horizontal_swipe"
    )

    var isNestedDragging by remember { mutableStateOf(false) }
    var rootExpandedOrigin by remember { mutableStateOf(Offset.Zero) }
    var measuredExpandedArtRect by remember { mutableStateOf<ArtworkRect?>(null) }
    var measuredVinylStageRect by remember { mutableStateOf<ArtworkRect?>(null) }

    // Rotación continua compartida entre el vinilo (CAPA 1) y la etiqueta circular central (CAPA 3).
    // Al pausar, el LaunchedEffect termina sin resetear el ángulo para reanudar sin saltos.
    var vinylRotationDegrees by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(
        uiState.isPlaying,
        uiState.playbackSpeed,
        uiState.visualizerStyle,
        currentSong.id
    ) {
        if (uiState.visualizerStyle != VisualizerStyle.VINYL || !uiState.isPlaying) {
            return@LaunchedEffect
        }
        var lastFrameNanos = 0L
        val baseDegreesPerSecond = 28f
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaSec = ((frameNanos - lastFrameNanos) / 1_000_000_000f)
                        .coerceIn(0f, 0.1f)
                    vinylRotationDegrees =
                        (vinylRotationDegrees + deltaSec * baseDegreesPerSecond * uiState.playbackSpeed) % 360f
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    val currentOnSkipNext by rememberUpdatedState(onSkipNext)
    val currentOnSkipPrevious by rememberUpdatedState(onSkipPrevious)

    // Color dinámico compartido entre Mini-Reproductor (0f) y Reproductor Expandido (1f)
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

    // Carga bajo demanda de carátula embebida / alta resolución para la canción activa
    val highResArtwork by produceState<HighResArtworkSource?>(
        initialValue = HighResArtworkLoader.peekCached(currentSong.id),
        key1 = currentSong.id,
        key2 = currentSong.contentUri
    ) {
        value = HighResArtworkLoader.loadForSong(
            context = context,
            songId = currentSong.id,
            contentUri = currentSong.contentUri
        )
    }
    val animatedBgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = tween(durationMillis = 450),
        label = "player_morph_bg"
    )

    val totalDuration = uiState.duration.coerceAtLeast(currentSong.duration).coerceAtLeast(1L)
    val effectivePosition = if (isDraggingSlider) {
        sliderDragPosition.toLong()
    } else {
        uiState.currentPosition.coerceIn(0L, totalDuration)
    }
    val isFavorite = uiState.favoriteSongIds.contains(currentSong.id)

    val currentLyricLine = remember(uiState.currentLyrics, effectivePosition) {
        val lyrics = uiState.currentLyrics
        if (lyrics.isEmpty()) {
            null
        } else {
            val idx = lyrics.indexOfLast { line ->
                val time = line.timeMs
                time != null && time <= effectivePosition
            }
            lyrics.getOrNull(if (idx >= 0) idx else 0)?.text?.takeIf { it.isNotBlank() }
        }
    }

    fun animateToState(target: Float) {
        coroutineScope.launch {
            expandProgress.animateTo(
                targetValue = target.coerceIn(0f, 1f),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 380f
                )
            )
        }
    }

    fun settleAfterVerticalDrag(velocityY: Float, isExpandingFromMini: Boolean) {
        val current = expandProgress.value
        val shouldExpand = when {
            velocityY < -600f -> true
            velocityY > 600f -> false
            isExpandingFromMini -> current > 0.35f
            else -> current > 0.65f
        }
        animateToState(if (shouldExpand) 1f else 0f)
    }

    fun animateEqTo(target: Float) {
        coroutineScope.launch {
            if (target > 0.5f && queueProgress.value > 0f) {
                queueProgress.snapTo(0f)
            }
            eqProgress.animateTo(
                targetValue = target.coerceIn(0f, 1f),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 380f
                )
            )
        }
    }

    fun settleEqAfterDrag(velocityY: Float) {
        val shouldKeepOpen = when {
            velocityY > 550f -> false
            velocityY < -550f -> true
            else -> eqProgress.value > 0.65f
        }
        animateEqTo(if (shouldKeepOpen) 1f else 0f)
    }

    fun animateQueueTo(target: Float) {
        coroutineScope.launch {
            if (target > 0.5f && eqProgress.value > 0f) {
                eqProgress.snapTo(0f)
            }
            queueProgress.animateTo(
                targetValue = target.coerceIn(0f, 1f),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 380f
                )
            )
        }
    }

    fun settleQueueAfterDrag(velocityY: Float) {
        val shouldKeepOpen = when {
            velocityY > 550f -> false
            velocityY < -550f -> true
            else -> queueProgress.value > 0.65f
        }
        animateQueueTo(if (shouldKeepOpen) 1f else 0f)
    }

    LaunchedEffect(expandProgress.value, expandProgress.isRunning) {
        if (expandProgress.value <= 0.001f && !expandProgress.isRunning) {
            if (viewMode != ExpandedPlayerViewMode.ARTWORK) {
                viewMode = ExpandedPlayerViewMode.ARTWORK
            }
            if (eqProgress.value > 0f) {
                eqProgress.snapTo(0f)
            }
            if (queueProgress.value > 0f) {
                queueProgress.snapTo(0f)
            }
        }
    }

    BackHandler(enabled = expandProgress.value > 0.5f) {
        when {
            queueProgress.value > 0.35f -> animateQueueTo(0f)
            eqProgress.value > 0.35f -> animateEqTo(0f)
            viewMode != ExpandedPlayerViewMode.ARTWORK -> viewMode = ExpandedPlayerViewMode.ARTWORK
            else -> animateToState(0f)
        }
    }

    val swipeThresholdPx = with(density) { 72.dp.toPx() }
    val maxVisualOffsetPx = with(density) { 42.dp.toPx() }
    val miniMetrics = miniPlayerMetricsFor(uiState.songItemSize)
    val navBarBottomDp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val statusBarTopDp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val collapsedHeightDp = miniMetrics.contentHeight + navBarBottomDp

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxHeightDp = maxHeight
        val maxWidthDp = maxWidth
        val expandedArtworkDecodePx = remember(maxWidthDp, density) {
            with(density) { (maxWidthDp - 48.dp).coerceAtLeast(256.dp).roundToPx() }
                .coerceIn(512, 1200)
        }
        val listThumbnailPx = remember(miniMetrics.artworkSize, density) {
            with(density) { miniMetrics.artworkSize.roundToPx() }.coerceAtLeast(64)
        }
        val totalTravelPx = with(density) {
            (maxHeightDp - collapsedHeightDp).coerceAtLeast(1.dp).toPx()
        }

        val progress = expandProgress.value.coerceIn(0f, 1f)
        val eqP = if (viewMode == ExpandedPlayerViewMode.ARTWORK) {
            eqProgress.value.coerceIn(0f, 1f)
        } else {
            0f
        }
        val queueP = if (viewMode == ExpandedPlayerViewMode.ARTWORK) {
            queueProgress.value.coerceIn(0f, 1f)
        } else {
            0f
        }
        val subPanelP = maxOf(eqP, queueP)
        val mainControlsAlpha = (1f - subPanelP * 2.2f).coerceIn(0f, 1f)
        val eqHeaderAlpha = ((eqP - 0.3f) / 0.7f).coerceIn(0f, 1f)
        val queueHeaderAlpha = ((queueP - 0.3f) / 0.7f).coerceIn(0f, 1f)
        val currentHeightDp = lerpDp(collapsedHeightDp, maxHeightDp, progress)
        val topCornerRadiusDp = lerpDp(20.dp, 0.dp, progress)
        val miniAlpha = (1f - progress * 2.4f).coerceIn(0f, 1f)
        val expandedAlpha = ((progress - 0.35f) / 0.65f).coerceIn(0f, 1f)
        val vinylRevealAlpha = ((progress - 0.55f) / 0.45f).coerceIn(0f, 1f) * (1f - subPanelP)

        val playerNestedScrollConnection = remember(totalTravelPx) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (eqProgress.value > 0.01f || queueProgress.value > 0.01f) {
                        return Offset.Zero
                    }
                    if (source != NestedScrollSource.UserInput) return Offset.Zero
                    if (isNestedDragging || (expandProgress.value < 0.999f && !expandProgress.isRunning)) {
                        val deltaProgress = -available.y / totalTravelPx
                        val next = (expandProgress.value + deltaProgress).coerceIn(0f, 1f)
                        val consumedY = -(next - expandProgress.value) * totalTravelPx
                        isNestedDragging = next < 0.999f
                        coroutineScope.launch {
                            expandProgress.snapTo(next)
                        }
                        return Offset(0f, consumedY)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    if (eqProgress.value > 0.01f || queueProgress.value > 0.01f) {
                        return Offset.Zero
                    }
                    if (source != NestedScrollSource.UserInput) return Offset.Zero
                    if (available.y > 0f) {
                        val next = (expandProgress.value - available.y / totalTravelPx).coerceIn(0f, 1f)
                        isNestedDragging = true
                        coroutineScope.launch {
                            expandProgress.snapTo(next)
                        }
                        return Offset(0f, available.y)
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    if (eqProgress.value > 0.01f || queueProgress.value > 0.01f) {
                        return Velocity.Zero
                    }
                    if (isNestedDragging || expandProgress.value < 0.999f) {
                        isNestedDragging = false
                        settleAfterVerticalDrag(velocityY = available.y, isExpandingFromMini = false)
                        return available
                    }
                    return Velocity.Zero
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    if (eqProgress.value > 0.01f || queueProgress.value > 0.01f) {
                        return Velocity.Zero
                    }
                    if (isNestedDragging || expandProgress.value < 0.999f) {
                        isNestedDragging = false
                        settleAfterVerticalDrag(velocityY = available.y, isExpandingFromMini = false)
                        return available
                    }
                    return Velocity.Zero
                }
            }
        }

        // Scrim oscuro detrás del reproductor al expandirse
        if (progress > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f * progress))
                    .then(
                        if (progress > 0.05f) {
                            Modifier.pointerInput(Unit) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    down.consume()
                                }
                            }
                        } else {
                            Modifier
                        }
                    )
            )
        }

        // Contenedor unificado superpuesto alineado al borde inferior
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(currentHeightDp),
            shape = RoundedCornerShape(
                topStart = topCornerRadiusDp,
                topEnd = topCornerRadiusDp,
                bottomStart = 0.dp,
                bottomEnd = 0.dp
            ),
            color = animatedBgColor,
            shadowElevation = 12.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(playerNestedScrollConnection)
            ) {
                // CAPA 1: Contenido del Reproductor Expandido (altura fija maxHeightDp)
                if (progress > 0.005f) {
                    val collapseDragModifier = Modifier.pointerInput(totalTravelPx) {
                        val velocityTracker = VelocityTracker()
                        detectVerticalDragGestures(
                            onDragStart = {
                                velocityTracker.resetTracking()
                            },
                            onDragCancel = {
                                settleAfterVerticalDrag(velocityY = 0f, isExpandingFromMini = false)
                            },
                            onDragEnd = {
                                val velocityY = velocityTracker.calculateVelocity().y
                                settleAfterVerticalDrag(velocityY = velocityY, isExpandingFromMini = false)
                            },
                            onVerticalDrag = { change, dragAmount ->
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                val next = (expandProgress.value - dragAmount / totalTravelPx).coerceIn(0f, 1f)
                                if (next < 1f || dragAmount > 0f) {
                                    change.consume()
                                    coroutineScope.launch {
                                        expandProgress.snapTo(next)
                                    }
                                }
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .requiredHeight(maxHeightDp)
                            .align(Alignment.TopCenter)
                            .onGloballyPositioned { coords ->
                                rootExpandedOrigin = coords.positionInRoot()
                            }
                            .graphicsLayer { alpha = expandedAlpha }
                    ) {
                        // Gradiente vertical sutil para legibilidad sobre cualquier color dinámico
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.06f),
                                            Color.Black.copy(alpha = 0.36f)
                                        )
                                    )
                                )
                        )

                        when (viewMode) {
                            ExpandedPlayerViewMode.ARTWORK -> {
                                val eqSheetHeightDp = (maxHeightDp - statusBarTopDp - 74.dp).coerceAtLeast(240.dp)
                                val eqSheetHeightPx = with(density) { eqSheetHeightDp.toPx() }
                                val eqPanelColor = lerpColor(animatedBgColor, Color.White, 0.08f)

                                val eqDragDismissModifier = Modifier.pointerInput(eqSheetHeightPx) {
                                    val tracker = VelocityTracker()
                                    detectVerticalDragGestures(
                                        onDragStart = {
                                            tracker.resetTracking()
                                        },
                                        onDragCancel = {
                                            settleEqAfterDrag(velocityY = 0f)
                                        },
                                        onDragEnd = {
                                            settleEqAfterDrag(velocityY = tracker.calculateVelocity().y)
                                        },
                                        onVerticalDrag = { change, dragAmount ->
                                            tracker.addPosition(change.uptimeMillis, change.position)
                                            change.consume()
                                            val next = (eqProgress.value - dragAmount / eqSheetHeightPx)
                                                .coerceIn(0f, 1f)
                                            coroutineScope.launch {
                                                eqProgress.snapTo(next)
                                            }
                                        }
                                    )
                                }

                                Box(modifier = Modifier.fillMaxSize()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .statusBarsPadding()
                                            .navigationBarsPadding()
                                            .graphicsLayer { alpha = mainControlsAlpha }
                                            .then(if (subPanelP <= 0.05f) collapseDragModifier else Modifier),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Spacer(modifier = Modifier.height(20.dp))

                                        // Carátula protagonista cuadrada con padding horizontal de 24.dp
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                                .padding(horizontal = 24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            VisualizerArtworkStage(
                                                song = currentSong,
                                                visualizerStyle = uiState.visualizerStyle,
                                                isPlaying = uiState.isPlaying,
                                                currentPositionMs = effectivePosition,
                                                playbackSpeed = uiState.playbackSpeed,
                                                equalizerState = uiState.equalizerState,
                                                vinylBaseColor = animatedBgColor,
                                                vinylRotationDegrees = vinylRotationDegrees,
                                                vinylRevealAlpha = vinylRevealAlpha,
                                                rootExpandedOrigin = rootExpandedOrigin,
                                                onStageRectChanged = { rect ->
                                                    measuredVinylStageRect = rect
                                                },
                                                onArtworkRectChanged = { rect ->
                                                    measuredExpandedArtRect = rect
                                                },
                                                onArtworkClick = {
                                                    if (subPanelP <= 0.05f &&
                                                        (uiState.currentLyrics.isNotEmpty() || currentSong.hasLyrics)
                                                    ) {
                                                        viewMode = ExpandedPlayerViewMode.LYRICS
                                                    }
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(1f, matchHeightConstraintsFirst = true)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(20.dp))

                                        // Bloque de Título y solo 2 iconos: Favorito y Tres puntos (⋮)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 24.dp, end = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = currentSong.title,
                                                    fontSize = 24.sp,
                                                    lineHeight = 29.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = currentSong.artist,
                                                    fontSize = 15.sp,
                                                    color = Color.White.copy(alpha = 0.72f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            IconButton(onClick = { onToggleFavorite(currentSong.id) }) {
                                                Icon(
                                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                    contentDescription = if (isFavorite) "Quitar de favoritos" else "Agregar a favoritos",
                                                    tint = if (isFavorite) Color(0xFFFF5C77) else Color.White.copy(alpha = 0.85f),
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }

                                            IconButton(onClick = { showMoreSheet = true }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.MoreVert,
                                                    contentDescription = "Más opciones",
                                                    tint = Color.White.copy(alpha = 0.85f),
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(18.dp))

                                        // Barra de progreso fina y minimalista (~3.dp) con tiempos debajo
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 24.dp)
                                        ) {
                                            MinimalistSeekBar(
                                                value = effectivePosition.toFloat(),
                                                valueRange = 0f..totalDuration.toFloat(),
                                                onValueChange = { newValue ->
                                                    isDraggingSlider = true
                                                    sliderDragPosition = newValue
                                                },
                                                onValueChangeFinished = {
                                                    onSeekTo(sliderDragPosition.toLong())
                                                    isDraggingSlider = false
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = formatMillis(effectivePosition),
                                                    fontSize = 12.sp,
                                                    color = Color.White.copy(alpha = 0.68f)
                                                )
                                                Text(
                                                    text = formatMillis(totalDuration),
                                                    fontSize = 12.sp,
                                                    color = Color.White.copy(alpha = 0.68f)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Controles de transporte limpios (solo 3 botones grandes en blanco/crema)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 24.dp),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = onSkipPrevious,
                                                modifier = Modifier.size(56.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.FastRewind,
                                                    contentDescription = "Anterior",
                                                    tint = PlayerTransportCream,
                                                    modifier = Modifier.size(44.dp)
                                                )
                                            }

                                            IconButton(
                                                onClick = onTogglePlayPause,
                                                modifier = Modifier.size(72.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                    contentDescription = if (uiState.isPlaying) "Pausar" else "Reproducir",
                                                    tint = PlayerTransportCream,
                                                    modifier = Modifier.size(60.dp)
                                                )
                                            }

                                            IconButton(
                                                onClick = onSkipNext,
                                                modifier = Modifier.size(56.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.FastForward,
                                                    contentDescription = "Siguiente",
                                                    tint = PlayerTransportCream,
                                                    modifier = Modifier.size(44.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(18.dp))

                                        // Barra inferior minimalista: Ecualizador | Letra actual / "Ver letras" | Fila
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = { animateEqTo(1f) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Tune,
                                                    contentDescription = "Ecualizador",
                                                    tint = if (uiState.equalizerState.enabled) {
                                                        LarkBlueAccent
                                                    } else {
                                                        Color.White.copy(alpha = 0.85f)
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }

                                            Text(
                                                text = currentLyricLine ?: "Ver letras",
                                                fontSize = 13.sp,
                                                color = if (currentLyricLine != null) {
                                                    Color.White.copy(alpha = 0.88f)
                                                } else {
                                                    Color.White.copy(alpha = 0.58f)
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { viewMode = ExpandedPlayerViewMode.LYRICS }
                                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                            )

                                            IconButton(
                                                onClick = { animateQueueTo(1f) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                                                    contentDescription = "Fila de reproducción",
                                                    tint = Color.White.copy(alpha = 0.85f),
                                                    modifier = Modifier.size(25.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Mini-cabecera y Panel deslizante de Ecualizador estilo MotionEqFragment
                                    if (eqP > 0.005f) {
                                        val eqTrackProgress = (effectivePosition.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f)

                                        // Mini-cabecera superior (deja espacio de 48.dp a la izquierda para la carátula morph)
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .align(Alignment.TopCenter)
                                                .statusBarsPadding()
                                                .graphicsLayer { alpha = eqHeaderAlpha }
                                                .then(eqDragDismissModifier)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(72.dp)
                                                    .clickable { animateEqTo(0f) }
                                                    .padding(start = 18.dp, end = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Spacer(modifier = Modifier.size(48.dp))
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = currentSong.title,
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = currentSong.artist,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color.White.copy(alpha = 0.72f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                IconButton(onClick = onTogglePlayPause) {
                                                    Icon(
                                                        imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                        contentDescription = if (uiState.isPlaying) "Pausar" else "Reproducir",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(30.dp)
                                                    )
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(2.dp)
                                                    .background(Color.White.copy(alpha = 0.14f))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(eqTrackProgress)
                                                        .height(2.dp)
                                                        .background(Color.White)
                                                )
                                            }
                                        }

                                        // Panel del Ecualizador deslizándose desde abajo
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(eqSheetHeightDp)
                                                .align(Alignment.BottomCenter)
                                                .graphicsLayer {
                                                    translationY = lerp(eqSheetHeightPx, 0f, eqP)
                                                },
                                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                                            color = eqPanelColor,
                                            shadowElevation = 10.dp
                                        ) {
                                            EqualizerPanelView(
                                                equalizerState = uiState.equalizerState,
                                                dragDismissModifier = eqDragDismissModifier,
                                                onDismiss = { animateEqTo(0f) },
                                                onSetEnabled = onSetEqualizerEnabled,
                                                onSelectPreset = onSelectEqualizerPreset,
                                                onSetBandLevel = onSetEqualizerBandLevel,
                                                onReset = onResetEqualizer,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .navigationBarsPadding()
                                            )
                                        }
                                    }

                                    // Mini-cabecera y Panel deslizante de Fila (Cola de reproducción) con Morph
                                    if (queueP > 0.005f) {
                                        val queueSheetHeightDp = (maxHeightDp - statusBarTopDp - 78.dp).coerceAtLeast(240.dp)
                                        val queueSheetHeightPx = with(density) { queueSheetHeightDp.toPx() }
                                        val queueTrackProgress = (effectivePosition.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f)
                                        val queueActivePillColor = lerpColor(animatedBgColor, Color(0xFFF6F2EA), 0.78f)

                                        val queueDragDismissModifier = Modifier.pointerInput(queueSheetHeightPx) {
                                            val tracker = VelocityTracker()
                                            detectVerticalDragGestures(
                                                onDragStart = {
                                                    tracker.resetTracking()
                                                },
                                                onDragCancel = {
                                                    settleQueueAfterDrag(velocityY = 0f)
                                                },
                                                onDragEnd = {
                                                    settleQueueAfterDrag(velocityY = tracker.calculateVelocity().y)
                                                },
                                                onVerticalDrag = { change, dragAmount ->
                                                    tracker.addPosition(change.uptimeMillis, change.position)
                                                    change.consume()
                                                    val next = (queueProgress.value - dragAmount / queueSheetHeightPx)
                                                        .coerceIn(0f, 1f)
                                                    coroutineScope.launch {
                                                        queueProgress.snapTo(next)
                                                    }
                                                }
                                            )
                                        }

                                        // Mini-cabecera superior de Fila (espacio 52.dp reservado para carátula Morph;
                                        // línea fina de progreso alineada únicamente debajo del texto a la derecha)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .align(Alignment.TopCenter)
                                                .statusBarsPadding()
                                                .height(76.dp)
                                                .graphicsLayer { alpha = queueHeaderAlpha }
                                                .then(queueDragDismissModifier)
                                                .clickable { animateQueueTo(0f) }
                                                .padding(start = 18.dp, end = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Spacer(modifier = Modifier.size(52.dp))
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = currentSong.title,
                                                            style = MaterialTheme.typography.bodyLarge,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = Color.White,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = currentSong.artist,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color.White.copy(alpha = 0.72f),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    IconButton(onClick = onTogglePlayPause) {
                                                        Icon(
                                                            imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                            contentDescription = if (uiState.isPlaying) "Pausar" else "Reproducir",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(30.dp)
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(4.dp))

                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(end = 6.dp)
                                                        .height(2.dp)
                                                        .clip(RoundedCornerShape(1.dp))
                                                        .background(Color.White.copy(alpha = 0.16f))
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth(queueTrackProgress)
                                                            .height(2.dp)
                                                            .clip(RoundedCornerShape(1.dp))
                                                            .background(Color.White)
                                                    )
                                                }
                                            }
                                        }

                                        // Panel de Fila deslizándose desde abajo (ancho completo, sin márgenes laterales)
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(queueSheetHeightDp)
                                                .align(Alignment.BottomCenter)
                                                .graphicsLayer {
                                                    translationY = lerp(queueSheetHeightPx, 0f, queueP)
                                                },
                                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                                            color = eqPanelColor,
                                            shadowElevation = 10.dp
                                        ) {
                                            QueuePanelView(
                                                currentSong = currentSong,
                                                queue = uiState.currentQueue,
                                                isPlaying = uiState.isPlaying,
                                                shuffleModeEnabled = uiState.shuffleModeEnabled,
                                                repeatMode = uiState.repeatMode,
                                                activePillColor = queueActivePillColor,
                                                dragDismissModifier = queueDragDismissModifier,
                                                onDismiss = { animateQueueTo(0f) },
                                                onSelectQueueIndex = onSelectQueueIndex,
                                                onClearQueueExceptCurrent = onClearQueueExceptCurrent,
                                                onMoveQueueItem = onMoveQueueItem,
                                                onSetRepeatOne = onSetPlaybackModeRepeatOne,
                                                onSetRepeatAll = onSetPlaybackModeRepeatAll,
                                                onSetShuffle = onSetPlaybackModeShuffle,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .navigationBarsPadding()
                                            )
                                        }
                                    }
                                }
                            }

                            ExpandedPlayerViewMode.LYRICS -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .statusBarsPadding()
                                        .navigationBarsPadding()
                                ) {
                                    SubViewSimpleHeader(
                                        title = "Letras",
                                        onBack = { viewMode = ExpandedPlayerViewMode.ARTWORK },
                                        modifier = collapseDragModifier
                                    )
                                    LyricsPanelView(
                                        songTitle = currentSong.title,
                                        artistName = currentSong.artist,
                                        lyrics = uiState.currentLyrics,
                                        currentPositionMs = effectivePosition,
                                        onSeekTo = onSeekTo,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // CAPA 2: Controles del Mini-Reproductor colapsado (Toque + Swipe H + Swipe V)
                if (miniAlpha > 0.01f) {
                    MiniPlayerControlsRow(
                        currentSong = currentSong,
                        isPlaying = uiState.isPlaying,
                        shuffleModeEnabled = uiState.shuffleModeEnabled,
                        repeatMode = uiState.repeatMode,
                        currentPosition = effectivePosition,
                        duration = totalDuration,
                        onTogglePlayPause = onTogglePlayPause,
                        onCyclePlaybackMode = onCyclePlaybackMode,
                        songItemSize = uiState.songItemSize,
                        showArtwork = false,
                        textTranslationX = animatedHorizontalDragOffset.coerceIn(-maxVisualOffsetPx, maxVisualOffsetPx),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .graphicsLayer { alpha = miniAlpha }
                            .pointerInput(totalTravelPx, swipeThresholdPx) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val touchSlop = viewConfiguration.touchSlop
                                    val velocityTracker = VelocityTracker()
                                    velocityTracker.addPosition(down.uptimeMillis, down.position)

                                    var axis = MiniPlayerDragAxis.UNDECIDED
                                    var totalDx = 0f
                                    var totalDy = 0f
                                    var lastPosition = down.position
                                    var lastUpConsumed = false

                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Main)
                                        val change = event.changes.firstOrNull { it.id == down.id }
                                            ?: event.changes.firstOrNull()
                                            ?: break

                                        if (!change.pressed) {
                                            lastUpConsumed = change.isConsumed
                                            break
                                        }

                                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                                        val stepDx = change.position.x - lastPosition.x
                                        val stepDy = change.position.y - lastPosition.y
                                        lastPosition = change.position
                                        totalDx += stepDx
                                        totalDy += stepDy

                                        if (axis == MiniPlayerDragAxis.UNDECIDED) {
                                            val absX = abs(totalDx)
                                            val absY = abs(totalDy)
                                            if (absX > touchSlop || absY > touchSlop) {
                                                axis = if (absX > absY && expandProgress.value < 0.05f) {
                                                    MiniPlayerDragAxis.HORIZONTAL
                                                } else {
                                                    MiniPlayerDragAxis.VERTICAL
                                                }
                                            }
                                        }

                                        when (axis) {
                                            MiniPlayerDragAxis.HORIZONTAL -> {
                                                change.consume()
                                                horizontalDragOffset = (horizontalDragOffset + stepDx)
                                                    .coerceIn(-maxVisualOffsetPx * 2.2f, maxVisualOffsetPx * 2.2f)
                                            }

                                            MiniPlayerDragAxis.VERTICAL -> {
                                                change.consume()
                                                val next = (expandProgress.value - stepDy / totalTravelPx)
                                                    .coerceIn(0f, 1f)
                                                coroutineScope.launch {
                                                    expandProgress.snapTo(next)
                                                }
                                            }

                                            MiniPlayerDragAxis.UNDECIDED -> Unit
                                        }
                                    }

                                    when (axis) {
                                        MiniPlayerDragAxis.UNDECIDED -> {
                                            if (!lastUpConsumed) {
                                                animateToState(1f)
                                            }
                                        }

                                        MiniPlayerDragAxis.HORIZONTAL -> {
                                            val finalOffset = horizontalDragOffset
                                            horizontalDragOffset = 0f
                                            when {
                                                finalOffset < -swipeThresholdPx -> currentOnSkipNext()
                                                finalOffset > swipeThresholdPx -> currentOnSkipPrevious()
                                            }
                                        }

                                        MiniPlayerDragAxis.VERTICAL -> {
                                            val velocityY = velocityTracker.calculateVelocity().y
                                            settleAfterVerticalDrag(
                                                velocityY = velocityY,
                                                isExpandingFromMini = true
                                            )
                                        }
                                    }
                                }
                            }
                    )
                }

                // CAPA 3: Carátula única compartida con Morph continuo (sincronizada con SongItemSize -> protagonista / 16.dp)
                val collapsedXPx = with(density) { miniMetrics.startPadding.toPx() }
                val collapsedYPx = with(density) { miniMetrics.verticalPadding.toPx() }
                val collapsedSizePx = with(density) { miniMetrics.artworkSize.toPx() }
                val collapsedCornerPx = with(density) { miniMetrics.artworkCornerRadius.toPx() }

                val fallbackTargetSizePx = with(density) { (maxWidthDp - 48.dp).coerceAtLeast(180.dp).toPx() }
                val fallbackTargetXPx = with(density) { (maxWidthDp.toPx() - fallbackTargetSizePx) / 2f }
                val fallbackTargetYPx = with(density) { (statusBarTopDp + 24.dp).toPx() }
                val targetRect = measuredExpandedArtRect ?: ArtworkRect(
                    xPx = fallbackTargetXPx,
                    yPx = fallbackTargetYPx,
                    sizePx = fallbackTargetSizePx
                )

                val showSharedAtExpanded = viewMode == ExpandedPlayerViewMode.ARTWORK
                val isVinylStyle = uiState.visualizerStyle == VisualizerStyle.VINYL
                val artProgress = if (showSharedAtExpanded) progress else 0f
                val artAlpha = if (showSharedAtExpanded) 1f else miniAlpha

                if (artAlpha > 0.01f) {
                    val baseX = lerp(collapsedXPx, targetRect.xPx, artProgress)
                    val baseY = lerp(collapsedYPx, targetRect.yPx, artProgress)
                    val baseSizePx = lerp(collapsedSizePx, targetRect.sizePx, artProgress)
                    val baseTargetCornerPx = if (
                        uiState.visualizerStyle == VisualizerStyle.CIRCULAR_SPECTRUM || isVinylStyle
                    ) {
                        targetRect.sizePx / 2f
                    } else {
                        with(density) { 16.dp.toPx() }
                    }
                    val baseCornerPx = lerp(collapsedCornerPx, baseTargetCornerPx, artProgress)

                    // Destino de la carátula en la mini-cabecera de Ecualizador (48.dp) o Fila (52.dp)
                    val targetHeaderSizeDp = if (queueP >= eqP) 52.dp else 48.dp
                    val eqArtXPx = with(density) { 18.dp.toPx() }
                    val eqArtYPx = with(density) { (statusBarTopDp + 12.dp).toPx() }
                    val eqArtSizePx = with(density) { targetHeaderSizeDp.toPx() }
                    val eqArtCornerPx = with(density) { 10.dp.toPx() }

                    val curX = lerp(baseX, eqArtXPx, subPanelP)
                    val curY = lerp(baseY, eqArtYPx, subPanelP)
                    val curSizePx = lerp(baseSizePx, eqArtSizePx, subPanelP)
                    val curSizeDp = with(density) { curSizePx.toDp() }
                    val curCornerDp = with(density) { lerp(baseCornerPx, eqArtCornerPx, subPanelP).toDp() }
                    val artworkShape = RoundedCornerShape(curCornerDp)

                    val swipeTranslationX = animatedHorizontalDragOffset
                        .coerceIn(-maxVisualOffsetPx, maxVisualOffsetPx) * (1f - artProgress)
                    val effectAlpha = expandedAlpha * (1f - subPanelP)
                    val shortestVinylAngle = ((vinylRotationDegrees % 360f) + 540f) % 360f - 180f
                    val artRotationZ = if (showSharedAtExpanded && isVinylStyle) {
                        shortestVinylAngle * artProgress * (1f - subPanelP)
                    } else {
                        0f
                    }

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (curX + swipeTranslationX).roundToInt(),
                                    y = curY.roundToInt()
                                )
                            }
                            .size(curSizeDp)
                            .graphicsLayer {
                                alpha = artAlpha
                                rotationZ = artRotationZ
                            }
                            .clip(artworkShape)
                            .background(LarkSurfaceDark)
                            .then(
                                when {
                                    showSharedAtExpanded &&
                                        uiState.visualizerStyle == VisualizerStyle.CIRCULAR_SPECTRUM &&
                                        effectAlpha > 0.01f -> {
                                        Modifier.border(
                                            width = 2.dp,
                                            color = LarkBlueAccent.copy(alpha = 0.6f * effectAlpha),
                                            shape = artworkShape
                                        )
                                    }

                                    showSharedAtExpanded && isVinylStyle && vinylRevealAlpha > 0.01f -> {
                                        Modifier.border(
                                            width = 2.5.dp,
                                            color = Color.Black.copy(alpha = 0.38f * vinylRevealAlpha),
                                            shape = artworkShape
                                        )
                                    }

                                    else -> Modifier
                                }
                            )
                            .then(
                                if (showSharedAtExpanded && progress > 0.9f && subPanelP <= 0.05f &&
                                    (uiState.currentLyrics.isNotEmpty() || currentSong.hasLyrics)
                                ) {
                                    Modifier.clickable { viewMode = ExpandedPlayerViewMode.LYRICS }
                                } else if (showSharedAtExpanded && subPanelP > 0.85f) {
                                    Modifier.clickable {
                                        if (queueP > 0.85f) {
                                            animateQueueTo(0f)
                                        } else {
                                            animateEqTo(0f)
                                        }
                                    }
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        ArtworkContent(
                            song = currentSong,
                            highResSource = highResArtwork,
                            targetPx = expandedArtworkDecodePx,
                            listThumbnailPx = listThumbnailPx,
                            iconSizeFraction = 0.42f
                        )

                        if (showSharedAtExpanded &&
                            uiState.visualizerStyle == VisualizerStyle.WAVEFORM &&
                            effectAlpha > 0.01f
                        ) {
                            WaveformArtworkOverlay(
                                song = currentSong,
                                isPlaying = uiState.isPlaying,
                                currentPositionMs = effectivePosition,
                                playbackSpeed = uiState.playbackSpeed,
                                equalizerState = uiState.equalizerState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = effectAlpha }
                            )
                        }
                    }
                }

                // CAPA 4: Brazo del tocadiscos por encima del disco y del borde de la etiqueta central
                if (showSharedAtExpanded && isVinylStyle && vinylRevealAlpha > 0.01f) {
                    val stageRect = measuredVinylStageRect ?: ArtworkRect(
                        xPx = fallbackTargetXPx,
                        yPx = fallbackTargetYPx,
                        sizePx = fallbackTargetSizePx
                    )
                    val stageSizeDp = with(density) { stageRect.sizePx.toDp() }
                    VinylTonearmOverlay(
                        isPlaying = uiState.isPlaying,
                        currentPositionMs = effectivePosition,
                        durationMs = totalDuration,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = stageRect.xPx.roundToInt(),
                                    y = stageRect.yPx.roundToInt()
                                )
                            }
                            .size(stageSizeDp)
                            .graphicsLayer { alpha = vinylRevealAlpha }
                    )
                }
            }
        }
    }

    // Menú contextual de los tres puntos (⋮) del reproductor
    if (showMoreSheet) {
        PlayerMoreBottomSheet(
            song = currentSong,
            visualizerStyle = uiState.visualizerStyle,
            playbackSpeed = uiState.playbackSpeed,
            sleepTimerOption = uiState.sleepTimerOption,
            sleepTimerRemainingMs = uiState.sleepTimerRemainingMs,
            onDismiss = { showMoreSheet = false },
            onEditMetadata = {
                showMoreSheet = false
                showEditDialog = true
            },
            onAddToPlaylist = {
                showMoreSheet = false
                showPlaylistDialog = true
            },
            onShare = {
                showMoreSheet = false
                shareSongAudio(context, currentSong)
            },
            onOpenVisualizer = {
                showMoreSheet = false
                showVisualizerDialog = true
            },
            onOpenSpeed = {
                showMoreSheet = false
                showSpeedDialog = true
            },
            onOpenSleepTimer = {
                showMoreSheet = false
                showSleepTimerDialog = true
            },
            onHide = {
                showMoreSheet = false
                onHideSong(currentSong.id)
                onSkipNext()
                Toast.makeText(
                    context,
                    "Canción ocultada (puedes restaurarla en Configuración)",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    if (showSpeedDialog) {
        PlaybackSpeedDialog(
            currentSpeed = uiState.playbackSpeed,
            onSelectSpeed = { speed ->
                onSetPlaybackSpeed(speed)
                showSpeedDialog = false
            },
            onDismiss = { showSpeedDialog = false }
        )
    }

    if (showSleepTimerDialog) {
        SleepTimerDialog(
            currentOption = uiState.sleepTimerOption,
            remainingMs = uiState.sleepTimerRemainingMs,
            onSelectOption = { option ->
                onSetSleepTimer(option)
                showSleepTimerDialog = false
            },
            onDismiss = { showSleepTimerDialog = false }
        )
    }

    if (showVisualizerDialog) {
        VisualizerPickerDialog(
            currentStyle = uiState.visualizerStyle,
            onSelectStyle = { style ->
                onSetVisualizerStyle(style)
                showVisualizerDialog = false
            },
            onDismiss = { showVisualizerDialog = false }
        )
    }

    if (showPlaylistDialog) {
        AddToPlaylistDialog(
            song = currentSong,
            playlists = uiState.playlists,
            onDismiss = { showPlaylistDialog = false },
            onSelectPlaylist = { playlistId ->
                onAddSongToPlaylist(playlistId, currentSong.id)
                Toast.makeText(context, "Agregada a la lista", Toast.LENGTH_SHORT).show()
                showPlaylistDialog = false
            },
            onCreateNewPlaylist = { name ->
                onCreatePlaylistAndAddSong(name, currentSong.id)
                Toast.makeText(context, "Lista \"$name\" creada", Toast.LENGTH_SHORT).show()
                showPlaylistDialog = false
            }
        )
    }

    if (showEditDialog) {
        val originalSong = uiState.rawSongs.find { it.id == currentSong.id } ?: currentSong
        val hasOverride = uiState.metadataOverrides.containsKey(currentSong.id)
        MediaInfoEditDialog(
            song = currentSong,
            originalSong = originalSong,
            hasCustomOverride = hasOverride,
            onSave = { title, artist, album ->
                onSaveSongMetadata(currentSong.id, title, artist, album)
                Toast.makeText(context, "Etiquetas actualizadas", Toast.LENGTH_SHORT).show()
                showEditDialog = false
            },
            onResetOriginal = {
                onResetSongMetadata(currentSong.id)
                Toast.makeText(context, "Etiquetas originales restauradas", Toast.LENGTH_SHORT).show()
                showEditDialog = false
            },
            onDismiss = { showEditDialog = false }
        )
    }
}

/**
 * Barra de progreso minimalista de ~3.dp con pulgar pequeño y discreto estilo Lark Player.
 */
@Composable
private fun MinimalistSeekBar(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val thumbRadiusDp by animateDpAsState(
        targetValue = if (isDragging) 7.dp else 5.dp,
        animationSpec = tween(120),
        label = "seek_thumb_radius"
    )

    fun mapXToValue(xPx: Float): Float {
        val f = (xPx / trackWidthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
        return valueRange.start + f * span
    }

    Canvas(
        modifier = modifier
            .height(24.dp)
            .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(valueRange) {
                detectTapGestures { offset ->
                    currentOnValueChange(mapXToValue(offset.x))
                    currentOnValueChangeFinished()
                }
            }
            .pointerInput(valueRange) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        currentOnValueChange(mapXToValue(offset.x))
                    },
                    onDragCancel = {
                        isDragging = false
                        currentOnValueChangeFinished()
                    },
                    onDragEnd = {
                        isDragging = false
                        currentOnValueChangeFinished()
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        currentOnValueChange(mapXToValue(change.position.x))
                    }
                )
            }
    ) {
        val trackHeight = 3.dp.toPx()
        val thumbRadius = thumbRadiusDp.toPx()
        val centerY = size.height / 2f
        val activeEndX = (fraction * size.width).coerceIn(0f, size.width)

        drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = trackHeight,
            cap = StrokeCap.Round
        )

        if (activeEndX > 0f) {
            drawLine(
                color = Color.White,
                start = Offset(0f, centerY),
                end = Offset(activeEndX, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round
            )
        }

        drawCircle(
            color = Color.White,
            radius = thumbRadius,
            center = Offset(activeEndX, centerY)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerMoreBottomSheet(
    song: Song,
    visualizerStyle: VisualizerStyle,
    playbackSpeed: Float,
    sleepTimerOption: SleepTimerOption,
    sleepTimerRemainingMs: Long,
    onDismiss: () -> Unit,
    onEditMetadata: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onShare: () -> Unit,
    onOpenVisualizer: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onHide: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val timerTrailing = when (sleepTimerOption) {
        SleepTimerOption.OFF -> "Desactivado"
        SleepTimerOption.END_OF_TRACK -> "Fin de pista"
        else -> formatMillis(sleepTimerRemainingMs)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PlayerMoreSheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            // Cabecera con carátula 48.dp, título, artista e icono de lápiz
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SongArtwork(
                    albumArtUri = song.albumArtUri,
                    cornerRadius = 8.dp,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.68f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onEditMetadata) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar etiquetas",
                        tint = LarkBlueAccent
                    )
                }
            }

            HorizontalDivider(
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Grupo 1
            MoreSheetActionRow(
                icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                label = "Agregar a la lista de reproducción",
                onClick = onAddToPlaylist
            )
            MoreSheetActionRow(
                icon = Icons.Default.Share,
                label = "Compartir",
                onClick = onShare
            )

            HorizontalDivider(
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.padding(vertical = 6.dp)
            )

            // Grupo 2
            MoreSheetActionRow(
                icon = Icons.Default.GraphicEq,
                label = "Visualizador de música",
                trailingText = visualizerStyle.label,
                onClick = onOpenVisualizer
            )
            MoreSheetActionRow(
                icon = Icons.Default.Speed,
                label = "Velocidad",
                trailingText = formatPlaybackSpeed(playbackSpeed),
                onClick = onOpenSpeed
            )
            MoreSheetActionRow(
                icon = Icons.Default.Timer,
                label = "Temporizador para dormir",
                trailingText = timerTrailing,
                trailingHighlight = sleepTimerOption != SleepTimerOption.OFF,
                onClick = onOpenSleepTimer
            )

            HorizontalDivider(
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.padding(vertical = 6.dp)
            )

            // Grupo 3
            MoreSheetActionRow(
                icon = Icons.Default.VisibilityOff,
                label = "Ocultar",
                onClick = onHide
            )
        }
    }
}

@Composable
private fun MoreSheetActionRow(
    icon: ImageVector,
    label: String,
    trailingText: String? = null,
    trailingHighlight: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingText != null) {
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelMedium,
                color = if (trailingHighlight) LarkBlueAccent else Color.White.copy(alpha = 0.6f),
                fontWeight = if (trailingHighlight) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun SubViewSimpleHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Volver a carátula",
                tint = Color.White
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

/**
 * Panel deslizante de Fila (Cola de reproducción) estilo Lark Player y MotionEq:
 * cabecera con chevron + título + ubicar/limpiar, filas limpias reordenables y 3 píldoras simétricas solo con iconos.
 */
@Composable
private fun QueuePanelView(
    currentSong: Song,
    queue: List<Song>,
    isPlaying: Boolean,
    shuffleModeEnabled: Boolean,
    repeatMode: Int,
    activePillColor: Color,
    dragDismissModifier: Modifier,
    onDismiss: () -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onClearQueueExceptCurrent: () -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit,
    onSetRepeatOne: () -> Unit,
    onSetRepeatAll: () -> Unit,
    onSetShuffle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRepeatOneActive = !shuffleModeEnabled && repeatMode == Player.REPEAT_MODE_ONE
    val isRepeatAllActive = !shuffleModeEnabled && repeatMode != Player.REPEAT_MODE_ONE
    val isShuffleActive = shuffleModeEnabled

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val hapticFeedback = LocalHapticFeedback.current
    val density = LocalDensity.current
    val rowHeightPx = remember(density) { with(density) { 64.dp.toPx() } }

    // Claves estables por instancia para que el arrastre de reordenamiento no cancele pointerInput
    val displayedQueue = remember { mutableStateListOf<QueueRowEntry>() }
    var draggingKey by remember { mutableStateOf<String?>(null) }
    var draggingIndex by remember { mutableIntStateOf(-1) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    val currentOnMoveQueueItem by rememberUpdatedState(onMoveQueueItem)

    LaunchedEffect(queue, draggingKey) {
        if (draggingKey != null) return@LaunchedEffect
        val seenCounts = HashMap<Long, Int>()
        val rebuilt = queue.map { song ->
            val occurrence = seenCounts.getOrDefault(song.id, 0)
            seenCounts[song.id] = occurrence + 1
            QueueRowEntry(
                stableKey = "${song.id}_$occurrence",
                song = song
            )
        }
        displayedQueue.clear()
        displayedQueue.addAll(rebuilt)
    }

    val currentSongIndex = displayedQueue.indexOfFirst { it.song.id == currentSong.id }

    Column(modifier = modifier) {
        // Cabecera arrastrable (solo aquí aplica dragDismissModifier para no interferir con el scroll)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(dragDismissModifier)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onDismiss)
                    .padding(top = 8.dp, bottom = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Cerrar fila",
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(28.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fila",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        if (currentSongIndex >= 0) {
                            coroutineScope.launch {
                                listState.animateScrollToItem(currentSongIndex)
                            }
                        }
                    },
                    enabled = currentSongIndex >= 0
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = "Ubicar canción actual",
                        tint = if (currentSongIndex >= 0) {
                            Color.White.copy(alpha = 0.85f)
                        } else {
                            Color.White.copy(alpha = 0.30f)
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(
                    onClick = onClearQueueExceptCurrent,
                    enabled = displayedQueue.size > 1
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CleaningServices,
                        contentDescription = "Limpiar cola",
                        tint = if (displayedQueue.size > 1) {
                            Color.White.copy(alpha = 0.85f)
                        } else {
                            Color.White.copy(alpha = 0.30f)
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Lista limpia de canciones en la cola con reordenamiento desde el asa derecha
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = 4.dp, bottom = 8.dp)
        ) {
            itemsIndexed(
                items = displayedQueue,
                key = { _, entry -> entry.stableKey }
            ) { index, entry ->
                val song = entry.song
                val isCurrent = song.id == currentSong.id
                val isDragged = draggingKey == entry.stableKey

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(if (isDragged) 1f else 0f)
                        .graphicsLayer {
                            translationY = if (isDragged) dragOffsetY else 0f
                            alpha = if (isDragged) 0.94f else 1f
                        }
                        .background(
                            if (isDragged) Color.White.copy(alpha = 0.08f) else Color.Transparent
                        )
                        .clickable { onSelectQueueIndex(index) }
                        .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SongArtwork(
                        albumArtUri = song.albumArtUri,
                        showEqualizerOverlay = isCurrent,
                        isPlaying = isPlaying && isCurrent,
                        cornerRadius = 8.dp,
                        equalizerBarColor = Color.White,
                        thumbnailSize = 48.dp,
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            fontSize = 15.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${song.artist} - ${song.album}",
                            fontSize = 12.5.sp,
                            color = Color.White.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .pointerInput(entry.stableKey, rowHeightPx) {
                                detectVerticalDragGestures(
                                    onDragStart = {
                                        val startIdx = displayedQueue.indexOfFirst { it.stableKey == entry.stableKey }
                                        if (startIdx >= 0) {
                                            draggingKey = entry.stableKey
                                            draggingIndex = startIdx
                                            dragOffsetY = 0f
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                    },
                                    onDragCancel = {
                                        draggingKey = null
                                        draggingIndex = -1
                                        dragOffsetY = 0f
                                    },
                                    onDragEnd = {
                                        draggingKey = null
                                        draggingIndex = -1
                                        dragOffsetY = 0f
                                    },
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        if (draggingKey != entry.stableKey || draggingIndex < 0) {
                                            return@detectVerticalDragGestures
                                        }
                                        dragOffsetY += dragAmount

                                        while (dragOffsetY > rowHeightPx * 0.6f && draggingIndex < displayedQueue.lastIndex) {
                                            val from = draggingIndex
                                            val to = from + 1
                                            val moved = displayedQueue.removeAt(from)
                                            displayedQueue.add(to, moved)
                                            draggingIndex = to
                                            dragOffsetY -= rowHeightPx
                                            currentOnMoveQueueItem(from, to)
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }

                                        while (dragOffsetY < -rowHeightPx * 0.6f && draggingIndex > 0) {
                                            val from = draggingIndex
                                            val to = from - 1
                                            val moved = displayedQueue.removeAt(from)
                                            displayedQueue.add(to, moved)
                                            draggingIndex = to
                                            dragOffsetY += rowHeightPx
                                            currentOnMoveQueueItem(from, to)
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DragHandle,
                            contentDescription = "Reordenar canción",
                            tint = Color.White.copy(alpha = if (isDragged) 0.85f else 0.45f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Barra inferior de 3 píldoras simétricas solo con iconos
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QueueModePillButton(
                icon = Icons.Rounded.RepeatOne,
                contentDescription = "Repetir una",
                active = isRepeatOneActive,
                activeContainerColor = activePillColor,
                onClick = onSetRepeatOne,
                modifier = Modifier.weight(1f)
            )
            QueueModePillButton(
                icon = Icons.Rounded.Repeat,
                contentDescription = "Repetir todo",
                active = isRepeatAllActive,
                activeContainerColor = activePillColor,
                onClick = onSetRepeatAll,
                modifier = Modifier.weight(1f)
            )
            QueueModePillButton(
                icon = Icons.Rounded.Shuffle,
                contentDescription = "Aleatorio",
                active = isShuffleActive,
                activeContainerColor = activePillColor,
                onClick = onSetShuffle,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QueueModePillButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    activeContainerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (active) activeContainerColor else Color.White.copy(alpha = 0.08f)
    val iconTint = if (active) Color(0xFF141C22) else Color.White.copy(alpha = 0.85f)

    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun rememberVisualizerPhaseAndGains(
    songId: Long,
    isPlaying: Boolean,
    currentPositionMs: Long,
    playbackSpeed: Float,
    equalizerState: EqualizerUiState
): Pair<Float, List<Float>> {
    val infiniteTransition = rememberInfiniteTransition(label = "visualizer_phase")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (1800f / playbackSpeed.coerceIn(0.5f, 2.0f)).toInt().coerceAtLeast(450),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    val eqGainFactors = remember(equalizerState) {
        val bassBonus = if (equalizerState.enabled) {
            (equalizerState.bassBoostStrength / 1000f) * 0.45f
        } else {
            0f
        }
        val bands = equalizerState.bands
        if (!equalizerState.enabled || bands.isEmpty()) {
            listOf(1f, 1f, 1f, 1f, 1f)
        } else {
            bands.mapIndexed { idx, band ->
                val span = (band.maxLevelMillibels - band.minLevelMillibels).coerceAtLeast(100)
                val normalized = (band.levelMillibels - band.minLevelMillibels).toFloat() / span.toFloat()
                val baseFactor = 0.6f + normalized * 0.9f
                if (idx == 0) baseFactor + bassBonus else baseFactor
            }
        }
    }

    val posPhase = (currentPositionMs % 10_000L) / 1000f
    val activePhase = if (isPlaying) phase + posPhase else 0.35f
    return activePhase to eqGainFactors
}

/**
 * Escenario central de espectro reactivo sin requerir RECORD_AUDIO.
 * En VisualizerStyle.NONE ocupa todo el espacio sin dibujar efectos adicionales.
 */
@Composable
private fun VisualizerArtworkStage(
    song: Song,
    visualizerStyle: VisualizerStyle,
    isPlaying: Boolean,
    currentPositionMs: Long,
    playbackSpeed: Float,
    equalizerState: EqualizerUiState,
    vinylBaseColor: Color,
    vinylRotationDegrees: Float,
    vinylRevealAlpha: Float,
    rootExpandedOrigin: Offset,
    onStageRectChanged: (ArtworkRect) -> Unit,
    onArtworkRectChanged: (ArtworkRect) -> Unit,
    onArtworkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reportStageRect: (androidx.compose.ui.layout.LayoutCoordinates) -> Unit = { coords ->
        val sizePx = min(coords.size.width, coords.size.height).toFloat()
        if (sizePx > 0f) {
            val topLeft = coords.positionInRoot() - rootExpandedOrigin
            onStageRectChanged(
                ArtworkRect(
                    xPx = topLeft.x + (coords.size.width - sizePx) / 2f,
                    yPx = topLeft.y + (coords.size.height - sizePx) / 2f,
                    sizePx = sizePx
                )
            )
        }
    }

    val reportRect: (androidx.compose.ui.layout.LayoutCoordinates) -> Unit = { coords ->
        val sizePx = min(coords.size.width, coords.size.height).toFloat()
        if (sizePx > 0f) {
            val topLeft = coords.positionInRoot() - rootExpandedOrigin
            onArtworkRectChanged(
                ArtworkRect(
                    xPx = topLeft.x + (coords.size.width - sizePx) / 2f,
                    yPx = topLeft.y + (coords.size.height - sizePx) / 2f,
                    sizePx = sizePx
                )
            )
        }
    }

    Box(
        modifier = modifier.onGloballyPositioned(reportStageRect),
        contentAlignment = Alignment.Center
    ) {
        if (visualizerStyle == VisualizerStyle.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned(reportRect)
                    .clickable(onClick = onArtworkClick)
            )
            return@Box
        }

        val (activePhase, eqGainFactors) = rememberVisualizerPhaseAndGains(
            songId = song.id,
            isPlaying = isPlaying,
            currentPositionMs = currentPositionMs,
            playbackSpeed = playbackSpeed,
            equalizerState = equalizerState
        )
        val songSeed = remember(song.id) { (song.id xor (song.id ushr 16)).toInt() }

        when (visualizerStyle) {
            VisualizerStyle.NONE -> Unit

            VisualizerStyle.CIRCULAR_SPECTRUM -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val baseRadius = size.minDimension * 0.34f
                    val maxBarLen = size.minDimension * 0.14f
                    val barCount = 56

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                LarkBlueAccent.copy(alpha = if (isPlaying) 0.24f else 0.08f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.49f
                        ),
                        radius = size.minDimension * 0.49f,
                        center = center
                    )

                    for (i in 0 until barCount) {
                        val angleRad = (i.toFloat() / barCount) * 2f * PI.toFloat()
                        val bandIdx = (i * eqGainFactors.size / barCount).coerceIn(0, eqGainFactors.lastIndex)
                        val eqBoost = eqGainFactors[bandIdx]
                        val harmonic = abs(
                            sin(angleRad * 4f + activePhase * 2.2f + (songSeed % 17)) * 0.55f +
                                cos(angleRad * 7f - activePhase * 1.6f) * 0.45f
                        ).toFloat()
                        val amplitude = if (isPlaying) {
                            (0.18f + harmonic * 0.82f) * eqBoost
                        } else {
                            0.14f
                        }.coerceIn(0.1f, 1.15f)

                        val barLength = maxBarLen * amplitude
                        val innerRadius = baseRadius + 6.dp.toPx()
                        val outerRadius = innerRadius + barLength

                        val start = Offset(
                            x = center.x + cos(angleRad) * innerRadius,
                            y = center.y + sin(angleRad) * innerRadius
                        )
                        val end = Offset(
                            x = center.x + cos(angleRad) * outerRadius,
                            y = center.y + sin(angleRad) * outerRadius
                        )

                        val barColor = if (i % 2 == 0) LarkBlueAccent else Color(0xFF42E695)
                        drawLine(
                            color = barColor.copy(alpha = if (isPlaying) 0.9f else 0.45f),
                            start = start,
                            end = end,
                            strokeWidth = 4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize(0.66f)
                        .onGloballyPositioned(reportRect)
                        .clickable(onClick = onArtworkClick)
                )
            }

            VisualizerStyle.BARS_SPECTRUM -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .onGloballyPositioned(reportRect)
                            .clickable(onClick = onArtworkClick)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        val barCount = 32
                        val spacing = 4.dp.toPx()
                        val totalSpacing = spacing * (barCount - 1)
                        val barWidth = ((size.width - totalSpacing) / barCount).coerceAtLeast(3f)

                        for (i in 0 until barCount) {
                            val centerDistance = abs(i - barCount / 2f) / (barCount / 2f)
                            val bandIdx = (i * eqGainFactors.size / barCount).coerceIn(0, eqGainFactors.lastIndex)
                            val eqBoost = eqGainFactors[bandIdx]
                            val wave = abs(
                                sin(activePhase * 2.4f + i * 0.42f + (songSeed % 11)) * 0.65f +
                                    cos(activePhase * 1.7f - i * 0.27f) * 0.35f
                            ).toFloat()
                            val envelope = 1f - (centerDistance * 0.35f)
                            val fraction = if (isPlaying) {
                                (0.16f + wave * 0.84f * envelope) * eqBoost
                            } else {
                                0.15f + (1f - centerDistance) * 0.1f
                            }.coerceIn(0.12f, 1f)

                            val barHeight = size.height * fraction
                            val left = i * (barWidth + spacing)
                            val top = (size.height - barHeight) / 2f

                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(LarkBlueAccent, LarkMiniPlayerGreen)
                                ),
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                            )
                        }
                    }
                }
            }

            VisualizerStyle.WAVEFORM -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.92f)
                        .onGloballyPositioned(reportRect)
                        .clickable(onClick = onArtworkClick)
                )
            }

            VisualizerStyle.VINYL -> {
                val (vinylMainColor, vinylInnerColor, vinylRimColor) = remember(vinylBaseColor) {
                    deriveVinylPalette(vinylBaseColor)
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = vinylRevealAlpha
                            val scale = lerp(0.88f, 1f, vinylRevealAlpha)
                            scaleX = scale
                            scaleY = scale
                        }
                ) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val discRadius = size.minDimension * 0.45f
                    val labelRadius = discRadius * 0.50f

                    // 1. Sombra radial suave debajo del disco
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.50f),
                                Color.Black.copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            center = Offset(center.x, center.y + discRadius * 0.06f),
                            radius = discRadius * 1.12f
                        ),
                        radius = discRadius * 1.12f,
                        center = Offset(center.x, center.y + discRadius * 0.06f)
                    )

                    // 2. Cuerpo principal del vinilo derivado del color dominante del reproductor
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                vinylInnerColor,
                                vinylMainColor,
                                vinylInnerColor
                            ),
                            center = center,
                            radius = discRadius
                        ),
                        radius = discRadius,
                        center = center
                    )

                    // 3. Surcos concéntricos y micro-destellos que giran con el disco
                    rotate(degrees = vinylRotationDegrees, pivot = center) {
                        val grooveCount = 26
                        val grooveStart = labelRadius * 1.06f
                        val grooveEnd = discRadius * 0.96f
                        val grooveStep = (grooveEnd - grooveStart) / grooveCount.toFloat()

                        for (i in 0..grooveCount) {
                            val r = grooveStart + i * grooveStep
                            val isTrackGap = (i == 7 || i == 15 || i == 22)
                            val strokeColor = when {
                                isTrackGap -> Color.Black.copy(alpha = 0.28f)
                                i % 2 == 0 -> Color.White.copy(alpha = 0.08f)
                                else -> Color.Black.copy(alpha = 0.16f)
                            }
                            drawCircle(
                                color = strokeColor,
                                radius = r,
                                center = center,
                                style = Stroke(width = if (isTrackGap) 1.5.dp.toPx() else 0.75.dp.toPx())
                            )
                        }

                        // Pequeños arcos de brillo sutil para hacer perceptible el giro
                        val shimmerRadius = (grooveStart + grooveEnd) * 0.54f
                        drawArc(
                            color = Color.White.copy(alpha = 0.06f),
                            startAngle = 15f,
                            sweepAngle = 52f,
                            useCenter = false,
                            topLeft = Offset(center.x - shimmerRadius, center.y - shimmerRadius),
                            size = Size(shimmerRadius * 2f, shimmerRadius * 2f),
                            style = Stroke(width = (grooveEnd - grooveStart) * 0.22f)
                        )
                        drawArc(
                            color = Color.White.copy(alpha = 0.05f),
                            startAngle = 195f,
                            sweepAngle = 52f,
                            useCenter = false,
                            topLeft = Offset(center.x - shimmerRadius, center.y - shimmerRadius),
                            size = Size(shimmerRadius * 2f, shimmerRadius * 2f),
                            style = Stroke(width = (grooveEnd - grooveStart) * 0.22f)
                        )
                    }

                    // 4. Reflejo diagonal fijo de luz respecto a la pantalla (SweepGradient)
                    val bandMidRadius = (labelRadius + discRadius) / 2f
                    val bandWidth = discRadius - labelRadius
                    drawCircle(
                        brush = Brush.sweepGradient(
                            0.0f to Color.Transparent,
                            0.07f to Color.White.copy(alpha = 0.10f),
                            0.14f to Color.Transparent,
                            0.46f to Color.Transparent,
                            0.57f to Color.White.copy(alpha = 0.12f),
                            0.67f to Color.Transparent,
                            1.0f to Color.Transparent,
                            center = center
                        ),
                        radius = bandMidRadius,
                        center = center,
                        style = Stroke(width = bandWidth)
                    )

                    // 5. Borde exterior sutilmente iluminado y anillo oscuro alrededor de la etiqueta central
                    drawCircle(
                        color = vinylRimColor,
                        radius = discRadius - 1.dp.toPx(),
                        center = center,
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.34f),
                        radius = labelRadius + 2.dp.toPx(),
                        center = center,
                        style = Stroke(width = 3.dp.toPx())
                    )
                }

                // 0.45f del escenario = 50% del diámetro del vinilo (0.90f)
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.45f)
                        .onGloballyPositioned(reportRect)
                        .clickable(onClick = onArtworkClick)
                )
            }
        }
    }
}

private fun deriveVinylPalette(baseColor: Color): Triple<Color, Color, Color> {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(baseColor.toArgb(), hsv)

    // Tono principal del disco: ligeramente más luminoso y saturado para contrastar sobre el fondo
    val mainHsv = hsv.copyOf()
    mainHsv[1] = (mainHsv[1] * 1.15f).coerceIn(0.08f, 0.58f)
    mainHsv[2] = (mainHsv[2] + 0.18f).coerceIn(0.28f, 0.50f)
    val mainColor = Color(android.graphics.Color.HSVToColor(mainHsv))

    val innerHsv = hsv.copyOf()
    innerHsv[1] = (innerHsv[1] * 1.10f).coerceIn(0.08f, 0.52f)
    innerHsv[2] = (innerHsv[2] + 0.10f).coerceIn(0.18f, 0.38f)
    val innerColor = Color(android.graphics.Color.HSVToColor(innerHsv))

    val rimHsv = hsv.copyOf()
    rimHsv[1] = (rimHsv[1] * 0.70f).coerceIn(0.04f, 0.40f)
    rimHsv[2] = (mainHsv[2] + 0.24f).coerceIn(0.55f, 0.85f)
    val rimColor = Color(android.graphics.Color.HSVToColor(rimHsv)).copy(alpha = 0.52f)

    return Triple(mainColor, innerColor, rimColor)
}

@Composable
private fun VinylTonearmOverlay(
    isPlaying: Boolean,
    currentPositionMs: Long,
    durationMs: Long,
    modifier: Modifier = Modifier
) {
    val playbackProgress = (currentPositionMs.toFloat() / durationMs.coerceAtLeast(1L).toFloat())
        .coerceIn(0f, 1f)
    // Calibrado para disco centrado en (0.50, 0.50), R = 0.45, rLabel = 0.225, pivote en (0.85, 0.09):
    // En pausa (-20°): aguja en reposo fuera del borde del disco.
    // En reproducción (-9° -> +8°): recorre desde el surco exterior hasta justo fuera de la etiqueta central.
    val targetArmAngle = if (isPlaying) {
        lerp(-9f, 8f, playbackProgress)
    } else {
        -20f
    }
    val animatedArmAngle by animateFloatAsState(
        targetValue = targetArmAngle,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "vinyl_tonearm_angle"
    )

    Canvas(modifier = modifier) {
        val s = size.minDimension
        val pivot = Offset(x = size.width * 0.85f, y = size.height * 0.09f)
        val shadowOffset = Offset(x = s * 0.010f, y = s * 0.016f)
        val shadowColor = Color.Black.copy(alpha = 0.30f)
        val armWhite = Color(0xFFF3F5F7)
        val armSilver = Color(0xFFDDE2E7)

        // Base fija del pivote
        drawCircle(
            color = shadowColor,
            radius = s * 0.056f,
            center = pivot + shadowOffset * 0.8f
        )
        drawCircle(
            color = armSilver,
            radius = s * 0.052f,
            center = pivot
        )

        rotate(degrees = animatedArmAngle, pivot = pivot) {
            // Contrapeso rectangular superior y cuello
            val neckTop = pivot.y - s * 0.072f
            val neckWidth = s * 0.022f
            drawLine(
                color = armWhite,
                start = Offset(pivot.x, pivot.y),
                end = Offset(pivot.x, neckTop),
                strokeWidth = neckWidth,
                cap = StrokeCap.Round
            )

            val weightWidth = s * 0.044f
            val weightHeight = s * 0.052f
            val weightTopLeft = Offset(
                x = pivot.x - weightWidth / 2f,
                y = pivot.y - s * 0.105f
            )
            val weightCorner = CornerRadius(s * 0.012f, s * 0.012f)
            drawRoundRect(
                color = shadowColor,
                topLeft = weightTopLeft + shadowOffset * 0.65f,
                size = Size(weightWidth, weightHeight),
                cornerRadius = weightCorner
            )
            drawRoundRect(
                color = armWhite,
                topLeft = weightTopLeft,
                size = Size(weightWidth, weightHeight),
                cornerRadius = weightCorner
            )

            // Brazo curvo minimalista hacia la etiqueta central
            val tip = Offset(x = pivot.x - s * 0.06f, y = pivot.y + s * 0.57f)
            val armPath = Path().apply {
                moveTo(pivot.x, pivot.y + s * 0.02f)
                cubicTo(
                    pivot.x + s * 0.016f, pivot.y + s * 0.18f,
                    pivot.x + s * 0.022f, pivot.y + s * 0.37f,
                    tip.x, tip.y
                )
            }
            val shadowPath = Path().apply {
                moveTo(pivot.x + shadowOffset.x, pivot.y + s * 0.02f + shadowOffset.y)
                cubicTo(
                    pivot.x + s * 0.016f + shadowOffset.x, pivot.y + s * 0.18f + shadowOffset.y,
                    pivot.x + s * 0.022f + shadowOffset.x, pivot.y + s * 0.37f + shadowOffset.y,
                    tip.x + shadowOffset.x, tip.y + shadowOffset.y
                )
            }
            drawPath(
                path = shadowPath,
                color = shadowColor,
                style = Stroke(
                    width = s * 0.018f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            drawPath(
                path = armPath,
                color = armWhite,
                style = Stroke(
                    width = s * 0.016f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Cápsula / aguja redondeada en la punta inferior
            val cartridgeWidth = s * 0.036f
            val cartridgeHeight = s * 0.072f
            val cartridgeCorner = CornerRadius(s * 0.016f, s * 0.016f)
            rotate(degrees = 22f, pivot = tip) {
                val cartTopLeft = Offset(
                    x = tip.x - cartridgeWidth / 2f,
                    y = tip.y - cartridgeHeight * 0.28f
                )
                drawRoundRect(
                    color = shadowColor,
                    topLeft = cartTopLeft + shadowOffset * 0.65f,
                    size = Size(cartridgeWidth, cartridgeHeight),
                    cornerRadius = cartridgeCorner
                )
                drawRoundRect(
                    color = armWhite,
                    topLeft = cartTopLeft,
                    size = Size(cartridgeWidth, cartridgeHeight),
                    cornerRadius = cartridgeCorner
                )
            }

            // Tapa circular blanca superior del pivote
            drawCircle(
                color = armWhite,
                radius = s * 0.038f,
                center = pivot
            )
        }
    }
}

@Composable
private fun WaveformArtworkOverlay(
    song: Song,
    isPlaying: Boolean,
    currentPositionMs: Long,
    playbackSpeed: Float,
    equalizerState: EqualizerUiState,
    modifier: Modifier = Modifier
) {
    val (activePhase, eqGainFactors) = rememberVisualizerPhaseAndGains(
        songId = song.id,
        isPlaying = isPlaying,
        currentPositionMs = currentPositionMs,
        playbackSpeed = playbackSpeed,
        equalizerState = equalizerState
    )

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.68f)
                        )
                    )
                )
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        ) {
            val midY = size.height / 2f
            val steps = 64
            val stepX = size.width / steps
            val bassFactor = eqGainFactors.firstOrNull() ?: 1f

            for (layer in 0..1) {
                val path = Path()
                val layerPhase = activePhase * (if (layer == 0) 2.1f else -1.5f)
                val maxAmp = size.height * (if (layer == 0) 0.38f else 0.24f) *
                    (if (isPlaying) bassFactor.coerceIn(0.7f, 1.35f) else 0.2f)

                for (s in 0..steps) {
                    val x = s * stepX
                    val normX = s.toFloat() / steps
                    val window = sin(normX * PI).toFloat()
                    val yOffset = sin(normX * 4f * PI.toFloat() + layerPhase).toFloat() *
                        maxAmp * window
                    val y = midY + yOffset
                    if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }

                drawPath(
                    path = path,
                    color = if (layer == 0) LarkBlueAccent else Color(0xFF42E695).copy(alpha = 0.75f),
                    style = Stroke(
                        width = if (layer == 0) 3.5.dp.toPx() else 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )
            }
        }
    }
}

@Composable
private fun ArtworkContent(
    song: Song,
    highResSource: HighResArtworkSource?,
    targetPx: Int,
    listThumbnailPx: Int,
    iconSizeFraction: Float = 0.42f
) {
    val context = LocalContext.current
    val imageRequest = remember(context, song.id, song.albumArtUri, highResSource, targetPx, listThumbnailPx) {
        val listThumbKey = song.albumArtUri
            ?.takeIf { it.isNotBlank() }
            ?.let { listArtworkMemoryCacheKey(it, listThumbnailPx) }

        when (highResSource) {
            null -> {
                if (listThumbKey != null) {
                    ImageRequest.Builder(context)
                        .data(song.albumArtUri)
                        .size(listThumbnailPx, listThumbnailPx)
                        .precision(Precision.INEXACT)
                        .memoryCacheKey(listThumbKey)
                        .placeholderMemoryCacheKey(listThumbKey)
                        .crossfade(false)
                        .build()
                } else {
                    null
                }
            }

            is HighResArtworkSource.EmbeddedBytes -> {
                ImageRequest.Builder(context)
                    .data(highResSource.bytes)
                    .size(targetPx, targetPx)
                    .precision(Precision.INEXACT)
                    .memoryCacheKey(playerArtworkHiResMemoryCacheKey(song.id, targetPx))
                    .placeholderMemoryCacheKey(listThumbKey)
                    .crossfade(false)
                    .build()
            }

            is HighResArtworkSource.LoadedBitmap -> {
                ImageRequest.Builder(context)
                    .data(highResSource.bitmap)
                    .size(targetPx, targetPx)
                    .precision(Precision.INEXACT)
                    .memoryCacheKey(playerArtworkHiResMemoryCacheKey(song.id, targetPx))
                    .placeholderMemoryCacheKey(listThumbKey)
                    .crossfade(false)
                    .build()
            }

            HighResArtworkSource.None -> {
                if (!song.albumArtUri.isNullOrBlank()) {
                    ImageRequest.Builder(context)
                        .data(song.albumArtUri)
                        .size(targetPx, targetPx)
                        .precision(Precision.INEXACT)
                        .memoryCacheKey(playerArtworkUriMemoryCacheKey(song.id, targetPx))
                        .placeholderMemoryCacheKey(listThumbKey)
                        .crossfade(false)
                        .build()
                } else {
                    null
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Album,
            contentDescription = null,
            tint = LarkTextSecondary.copy(alpha = 0.4f),
            modifier = Modifier.size((maxWidth * iconSizeFraction).coerceIn(22.dp, 96.dp))
        )
        if (imageRequest != null) {
            AsyncImage(
                model = imageRequest,
                contentDescription = "Carátula del álbum",
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun EqualizerPanelView(
    equalizerState: EqualizerUiState,
    dragDismissModifier: Modifier,
    onDismiss: () -> Unit,
    onSetEnabled: (Boolean) -> Unit,
    onSelectPreset: (EqualizerPreset) -> Unit,
    onSetBandLevel: (Int, Int) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentAlpha by animateFloatAsState(
        targetValue = if (equalizerState.enabled) 1f else 0.42f,
        animationSpec = tween(220),
        label = "eq_enabled_alpha"
    )

    Column(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .padding(bottom = 10.dp)
    ) {
        // Zona de arrastre y cabecera del panel (chevron + título + Reiniciar + Switch)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(dragDismissModifier)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onDismiss)
                    .padding(top = 6.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Cerrar ecualizador",
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(28.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Ecualizador",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onReset)
                            .padding(vertical = 3.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reiniciar ecualizador",
                            tint = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Reiniciar",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }

                Switch(
                    checked = equalizerState.enabled,
                    onCheckedChange = onSetEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF0E171E),
                        checkedTrackColor = Color.White,
                        uncheckedThumbColor = Color.White.copy(alpha = 0.85f),
                        uncheckedTrackColor = Color.White.copy(alpha = 0.22f),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Consola de barras verticales lado a lado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp)
                .graphicsLayer { alpha = contentAlpha },
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            equalizerState.bands.forEachIndexed { index, band ->
                VerticalEqualizerBandSlider(
                    band = band,
                    bandIndex = index,
                    onLevelChange = { level -> onSetBandLevel(band.index, level) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cuadrícula desplazable de 2 columnas con los 16 preajustes de Lark Player
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .graphicsLayer { alpha = contentAlpha },
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 14.dp)
        ) {
            gridItems(
                items = EqualizerPreset.entries,
                key = { it.name }
            ) { preset ->
                val isSelected = equalizerState.preset == preset && equalizerState.enabled
                EqualizerPresetCard(
                    preset = preset,
                    selected = isSelected,
                    onClick = { onSelectPreset(preset) }
                )
            }
        }
    }
}

@Composable
private fun VerticalEqualizerBandSlider(
    band: com.example.melody.domain.model.EqualizerBand,
    bandIndex: Int,
    onLevelChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val minLevel = band.minLevelMillibels.toFloat()
    val maxLevel = band.maxLevelMillibels.toFloat().coerceAtLeast(minLevel + 100f)
    val span = (maxLevel - minLevel).coerceAtLeast(1f)
    val targetFraction = ((band.levelMillibels.toFloat() - minLevel) / span).coerceIn(0f, 1f)

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(targetFraction) }
    var trackHeightPx by remember { mutableFloatStateOf(1f) }
    val currentOnLevelChange by rememberUpdatedState(onLevelChange)

    // Animación fluida en cascada/onda al cambiar de preajuste; 1:1 al arrastrar
    val animatedFraction by animateFloatAsState(
        targetValue = if (isDragging) dragFraction else targetFraction,
        animationSpec = if (isDragging) {
            tween(durationMillis = 0)
        } else {
            spring(
                dampingRatio = 0.78f,
                stiffness = (360f - bandIndex * 22f).coerceAtLeast(200f)
            )
        },
        label = "eq_band_$bandIndex"
    )

    val displayedLevelMb = if (isDragging) {
        (minLevel + dragFraction * span).roundToInt()
    } else {
        band.levelMillibels
    }
    val dbValue = (displayedLevelMb / 100f).roundToInt()
    val dbLabel = when {
        dbValue > 0 -> "+$dbValue"
        else -> dbValue.toString()
    }

    fun yToFraction(yPx: Float, thumbRadiusPx: Float): Float {
        val top = thumbRadiusPx
        val bottom = (trackHeightPx - thumbRadiusPx).coerceAtLeast(top + 1f)
        val clamped = yPx.coerceIn(top, bottom)
        return (1f - (clamped - top) / (bottom - top)).coerceIn(0f, 1f)
    }

    val thumbRadiusDp = 9.dp
    val thumbRadiusPx = with(LocalDensity.current) { thumbRadiusDp.toPx() }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = dbLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (dbValue != 0) Color.White else Color.White.copy(alpha = 0.72f),
            maxLines = 1
        )

        Spacer(modifier = Modifier.height(6.dp))

        Canvas(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .onSizeChanged { trackHeightPx = it.height.toFloat().coerceAtLeast(1f) }
                .pointerInput(band.index, minLevel, maxLevel) {
                    detectTapGestures { offset ->
                        val frac = yToFraction(offset.y, thumbRadiusPx)
                        dragFraction = frac
                        currentOnLevelChange((minLevel + frac * span).roundToInt())
                    }
                }
                .pointerInput(band.index, minLevel, maxLevel) {
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            val frac = yToFraction(offset.y, thumbRadiusPx)
                            dragFraction = frac
                            currentOnLevelChange((minLevel + frac * span).roundToInt())
                        },
                        onDragCancel = { isDragging = false },
                        onDragEnd = { isDragging = false },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            val frac = yToFraction(change.position.y, thumbRadiusPx)
                            dragFraction = frac
                            currentOnLevelChange((minLevel + frac * span).roundToInt())
                        }
                    )
                }
        ) {
            val centerX = size.width / 2f
            val topY = thumbRadiusPx
            val bottomY = (size.height - thumbRadiusPx).coerceAtLeast(topY + 1f)
            val usableHeight = bottomY - topY
            val zeroFraction = ((0f - minLevel) / span).coerceIn(0f, 1f)
            val zeroY = bottomY - zeroFraction * usableHeight
            val thumbY = bottomY - animatedFraction * usableHeight
            val strokePx = 4.dp.toPx()

            // Pista vertical translúcida completa
            drawLine(
                color = Color.White.copy(alpha = 0.22f),
                start = Offset(centerX, topY),
                end = Offset(centerX, bottomY),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )

            // Relleno activo desde el centro (0 dB) hasta el pulgar
            drawLine(
                color = Color.White.copy(alpha = 0.92f),
                start = Offset(centerX, zeroY),
                end = Offset(centerX, thumbY),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )

            // Marca sutil del centro (0 dB)
            drawCircle(
                color = Color.White.copy(alpha = 0.45f),
                radius = 2.5.dp.toPx(),
                center = Offset(centerX, zeroY)
            )

            // Círculo blanco deslizante
            drawCircle(
                color = Color.White,
                radius = if (isDragging) thumbRadiusPx * 1.12f else thumbRadiusPx,
                center = Offset(centerX, thumbY)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = band.shortFrequencyLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.72f),
            maxLines = 1
        )
    }
}

@Composable
private fun EqualizerPresetCard(
    preset: EqualizerPreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (selected) {
        Color.White.copy(alpha = 0.2f)
    } else {
        Color.Black.copy(alpha = 0.2f)
    }
    val borderColor = if (selected) {
        Color.White.copy(alpha = 0.9f)
    } else {
        Color.White.copy(alpha = 0.14f)
    }
    val contentColor = if (selected) Color.White else Color.White.copy(alpha = 0.85f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.Start
    ) {
        Icon(
            imageVector = presetIconFor(preset),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = preset.label,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun presetIconFor(preset: EqualizerPreset): ImageVector = when (preset) {
    EqualizerPreset.CUSTOM -> Icons.Rounded.Tune
    EqualizerPreset.BASS_BOOST -> Icons.Rounded.Speaker
    EqualizerPreset.VOCAL_BOOST -> Icons.Rounded.Mic
    EqualizerPreset.TREBLE_BOOST -> Icons.Rounded.AutoAwesome
    EqualizerPreset.NORMAL -> Icons.Rounded.Equalizer
    EqualizerPreset.POP -> Icons.Rounded.Star
    EqualizerPreset.HIP_HOP -> Icons.Rounded.GraphicEq
    EqualizerPreset.ROCK -> Icons.Rounded.Bolt
    EqualizerPreset.ELECTRONIC -> Icons.Rounded.ElectricBolt
    EqualizerPreset.HEAVY_METAL -> Icons.Rounded.RecordVoiceOver
    EqualizerPreset.RNB -> Icons.Rounded.Nightlife
    EqualizerPreset.FOLK -> Icons.Rounded.MusicNote
    EqualizerPreset.DANCE -> Icons.Rounded.Celebration
    EqualizerPreset.JAZZ -> Icons.AutoMirrored.Rounded.QueueMusic
    EqualizerPreset.CLASSICAL -> Icons.Rounded.Piano
    EqualizerPreset.LATIN -> Icons.Rounded.GraphicEq
}

@Composable
private fun VisualizerPickerDialog(
    currentStyle: VisualizerStyle,
    onSelectStyle: (VisualizerStyle) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LarkSurfaceDark,
        icon = {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = null,
                tint = LarkBlueAccent
            )
        },
        title = {
            Text(
                text = "Visualizador de música",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VisualizerStyle.entries.forEach { style ->
                    val selected = currentStyle == style
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) LarkSurfaceElevated else Color.Transparent)
                            .clickable { onSelectStyle(style) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = style.label,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) LarkBlueAccent else Color.White
                            )
                            Text(
                                text = style.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = LarkTextSecondary
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = LarkBlueAccent
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = LarkBlueAccent)
            }
        }
    )
}

@Composable
private fun PlaybackSpeedDialog(
    currentSpeed: Float,
    onSelectSpeed: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LarkSurfaceDark,
        icon = {
            Icon(
                imageVector = Icons.Default.Speed,
                contentDescription = null,
                tint = LarkBlueAccent
            )
        },
        title = {
            Text(
                text = "Velocidad de reproducción",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PLAYBACK_SPEED_OPTIONS.forEach { speed ->
                    val selected = abs(currentSpeed - speed) < 0.01f
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) LarkSurfaceElevated else Color.Transparent)
                            .clickable { onSelectSpeed(speed) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (speed == 1.0f) "1.0x (Normal)" else formatPlaybackSpeed(speed),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) LarkBlueAccent else Color.White
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = LarkBlueAccent
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = LarkBlueAccent)
            }
        }
    )
}

@Composable
private fun SleepTimerDialog(
    currentOption: SleepTimerOption,
    remainingMs: Long,
    onSelectOption: (SleepTimerOption) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LarkSurfaceDark,
        icon = {
            Icon(
                imageVector = Icons.Default.Timer,
                contentDescription = null,
                tint = LarkBlueAccent
            )
        },
        title = {
            Text(
                text = "Temporizador para dormir",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (currentOption != SleepTimerOption.OFF) {
                    val activeStatus = if (currentOption == SleepTimerOption.END_OF_TRACK) {
                        "Se pausará al terminar la canción actual"
                    } else {
                        "Tiempo restante: ${formatMillis(remainingMs)}"
                    }
                    Text(
                        text = activeStatus,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = LarkBlueAccent,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                SleepTimerOption.entries.forEach { option ->
                    val selected = currentOption == option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) LarkSurfaceElevated else Color.Transparent)
                            .clickable { onSelectOption(option) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) LarkBlueAccent else Color.White
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = LarkBlueAccent
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = LarkBlueAccent)
            }
        }
    )
}

@Composable
private fun LyricsPanelView(
    songTitle: String,
    artistName: String,
    lyrics: List<LyricLine>,
    currentPositionMs: Long,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    val activeIndex = remember(lyrics, currentPositionMs) {
        if (lyrics.isEmpty()) -1
        else {
            val idx = lyrics.indexOfLast { line ->
                val time = line.timeMs
                time != null && time <= currentPositionMs
            }
            if (idx >= 0) idx else 0
        }
    }

    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0 && activeIndex < lyrics.size) {
            listState.animateScrollToItem(
                index = (activeIndex - 2).coerceAtLeast(0)
            )
        }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.Black.copy(alpha = 0.24f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = songTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = artistName,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (lyrics.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lyrics,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No se encontró archivo .lrc para esta canción",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Coloca un archivo .lrc con el mismo nombre de la canción en su carpeta para ver las letras sincronizadas aquí.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 48.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                itemsIndexed(lyrics) { index, line ->
                    val isCurrentLine = index == activeIndex
                    Text(
                        text = line.text,
                        style = if (isCurrentLine) {
                            MaterialTheme.typography.titleMedium
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        fontWeight = if (isCurrentLine) FontWeight.Bold else FontWeight.Normal,
                        color = if (isCurrentLine) LarkBlueAccent else Color.White.copy(alpha = 0.68f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = line.timeMs != null) {
                                line.timeMs?.let { onSeekTo(it) }
                            }
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

private fun formatPlaybackSpeed(speed: Float): String {
    return if (speed % 1.0f == 0f) {
        String.format(Locale.US, "%.1fx", speed)
    } else {
        String.format(Locale.US, "%.2fx", speed).trimEnd('0')
    }
}

private fun formatMillis(millis: Long): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
