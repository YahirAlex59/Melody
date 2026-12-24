package com.example.melody.ui.player

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.media3.common.Player
import coil.compose.AsyncImage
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
    LYRICS,
    EQUALIZER,
    QUEUE
}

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
    onSetPlaybackSpeed: (Float) -> Unit,
    onSetSleepTimer: (SleepTimerOption) -> Unit,
    onSetVisualizerStyle: (VisualizerStyle) -> Unit,
    onSetEqualizerEnabled: (Boolean) -> Unit,
    onSelectEqualizerPreset: (EqualizerPreset) -> Unit,
    onSetEqualizerBandLevel: (Int, Int) -> Unit,
    onSetBassBoostStrength: (Int) -> Unit,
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

    val currentOnSkipNext by rememberUpdatedState(onSkipNext)
    val currentOnSkipPrevious by rememberUpdatedState(onSkipPrevious)

    // Color dinámico compartido entre Mini-Reproductor (0f) y Reproductor Expandido (1f)
    val targetBgColor by produceState(
        initialValue = DefaultMiniPlayerBackground,
        key1 = currentSong.albumArtUri
    ) {
        value = extractMiniPlayerColor(context, currentSong.albumArtUri)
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

    LaunchedEffect(expandProgress.value, expandProgress.isRunning) {
        if (expandProgress.value <= 0.001f && !expandProgress.isRunning && viewMode != ExpandedPlayerViewMode.ARTWORK) {
            viewMode = ExpandedPlayerViewMode.ARTWORK
        }
    }

    BackHandler(enabled = expandProgress.value > 0.5f) {
        if (viewMode != ExpandedPlayerViewMode.ARTWORK) {
            viewMode = ExpandedPlayerViewMode.ARTWORK
        } else {
            animateToState(0f)
        }
    }

    val swipeThresholdPx = with(density) { 72.dp.toPx() }
    val maxVisualOffsetPx = with(density) { 42.dp.toPx() }
    val navBarBottomDp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val statusBarTopDp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val collapsedHeightDp = MiniPlayerCollapsedContentHeight + navBarBottomDp

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxHeightDp = maxHeight
        val maxWidthDp = maxWidth
        val totalTravelPx = with(density) {
            (maxHeightDp - collapsedHeightDp).coerceAtLeast(1.dp).toPx()
        }

        val progress = expandProgress.value.coerceIn(0f, 1f)
        val currentHeightDp = lerpDp(collapsedHeightDp, maxHeightDp, progress)
        val topCornerRadiusDp = lerpDp(20.dp, 0.dp, progress)
        val miniAlpha = (1f - progress * 2.4f).coerceIn(0f, 1f)
        val expandedAlpha = ((progress - 0.35f) / 0.65f).coerceIn(0f, 1f)

        val playerNestedScrollConnection = remember(totalTravelPx) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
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
                    if (isNestedDragging || expandProgress.value < 0.999f) {
                        isNestedDragging = false
                        settleAfterVerticalDrag(velocityY = available.y, isExpandingFromMini = false)
                        return available
                    }
                    return Velocity.Zero
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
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
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .statusBarsPadding()
                                        .navigationBarsPadding()
                                        .then(collapseDragModifier),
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
                                            rootExpandedOrigin = rootExpandedOrigin,
                                            onArtworkRectChanged = { rect ->
                                                measuredExpandedArtRect = rect
                                            },
                                            onArtworkClick = {
                                                if (uiState.currentLyrics.isNotEmpty() || currentSong.hasLyrics) {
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
                                            onClick = { viewMode = ExpandedPlayerViewMode.EQUALIZER }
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
                                            onClick = { viewMode = ExpandedPlayerViewMode.QUEUE }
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
                            }

                            ExpandedPlayerViewMode.QUEUE -> {
                                QueueSubView(
                                    currentSong = currentSong,
                                    queue = uiState.currentQueue,
                                    isPlaying = uiState.isPlaying,
                                    shuffleModeEnabled = uiState.shuffleModeEnabled,
                                    repeatMode = uiState.repeatMode,
                                    progress = (effectivePosition.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f),
                                    collapseDragModifier = collapseDragModifier,
                                    onBackToArtwork = { viewMode = ExpandedPlayerViewMode.ARTWORK },
                                    onTogglePlayPause = onTogglePlayPause,
                                    onSelectQueueIndex = onSelectQueueIndex,
                                    onSetRepeatOne = onSetPlaybackModeRepeatOne,
                                    onSetRepeatAll = onSetPlaybackModeRepeatAll,
                                    onSetShuffle = onSetPlaybackModeShuffle
                                )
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

                            ExpandedPlayerViewMode.EQUALIZER -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .statusBarsPadding()
                                        .navigationBarsPadding()
                                ) {
                                    SubViewSimpleHeader(
                                        title = "Ecualizador",
                                        onBack = { viewMode = ExpandedPlayerViewMode.ARTWORK },
                                        modifier = collapseDragModifier
                                    )
                                    EqualizerPanelView(
                                        equalizerState = uiState.equalizerState,
                                        onSetEnabled = onSetEqualizerEnabled,
                                        onSelectPreset = onSelectEqualizerPreset,
                                        onSetBandLevel = onSetEqualizerBandLevel,
                                        onSetBassBoost = onSetBassBoostStrength,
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

                // CAPA 3: Carátula única compartida con Morph continuo (48.dp / 8.dp -> protagonista / 16.dp)
                val collapsedXPx = with(density) { 14.dp.toPx() }
                val collapsedYPx = with(density) { 10.dp.toPx() }
                val collapsedSizePx = with(density) { 48.dp.toPx() }
                val collapsedCornerPx = with(density) { 8.dp.toPx() }

                val fallbackTargetSizePx = with(density) { (maxWidthDp - 48.dp).coerceAtLeast(180.dp).toPx() }
                val fallbackTargetXPx = with(density) { (maxWidthDp.toPx() - fallbackTargetSizePx) / 2f }
                val fallbackTargetYPx = with(density) { (statusBarTopDp + 24.dp).toPx() }
                val targetRect = measuredExpandedArtRect ?: ArtworkRect(
                    xPx = fallbackTargetXPx,
                    yPx = fallbackTargetYPx,
                    sizePx = fallbackTargetSizePx
                )

                val showSharedAtExpanded = viewMode == ExpandedPlayerViewMode.ARTWORK
                val artProgress = if (showSharedAtExpanded) progress else 0f
                val artAlpha = if (showSharedAtExpanded) 1f else miniAlpha

                if (artAlpha > 0.01f) {
                    val curX = lerp(collapsedXPx, targetRect.xPx, artProgress)
                    val curY = lerp(collapsedYPx, targetRect.yPx, artProgress)
                    val curSizePx = lerp(collapsedSizePx, targetRect.sizePx, artProgress)
                    val curSizeDp = with(density) { curSizePx.toDp() }
                    val targetCornerPx = if (uiState.visualizerStyle == VisualizerStyle.CIRCULAR_SPECTRUM) {
                        targetRect.sizePx / 2f
                    } else {
                        with(density) { 16.dp.toPx() }
                    }
                    val curCornerDp = with(density) { lerp(collapsedCornerPx, targetCornerPx, artProgress).toDp() }
                    val artworkShape = RoundedCornerShape(curCornerDp)

                    val swipeTranslationX = animatedHorizontalDragOffset
                        .coerceIn(-maxVisualOffsetPx, maxVisualOffsetPx) * (1f - artProgress)

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (curX + swipeTranslationX).roundToInt(),
                                    y = curY.roundToInt()
                                )
                            }
                            .size(curSizeDp)
                            .graphicsLayer { alpha = artAlpha }
                            .clip(artworkShape)
                            .background(LarkSurfaceDark)
                            .then(
                                if (showSharedAtExpanded &&
                                    uiState.visualizerStyle == VisualizerStyle.CIRCULAR_SPECTRUM &&
                                    expandedAlpha > 0.01f
                                ) {
                                    Modifier.border(
                                        width = 2.dp,
                                        color = LarkBlueAccent.copy(alpha = 0.6f * expandedAlpha),
                                        shape = artworkShape
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .then(
                                if (showSharedAtExpanded && progress > 0.9f &&
                                    (uiState.currentLyrics.isNotEmpty() || currentSong.hasLyrics)
                                ) {
                                    Modifier.clickable { viewMode = ExpandedPlayerViewMode.LYRICS }
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        ArtworkContent(
                            albumArtUri = currentSong.albumArtUri,
                            iconSizeFraction = 0.42f
                        )

                        if (showSharedAtExpanded &&
                            uiState.visualizerStyle == VisualizerStyle.WAVEFORM &&
                            expandedAlpha > 0.01f
                        ) {
                            WaveformArtworkOverlay(
                                song = currentSong,
                                isPlaying = uiState.isPlaying,
                                currentPositionMs = effectivePosition,
                                playbackSpeed = uiState.playbackSpeed,
                                equalizerState = uiState.equalizerState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = expandedAlpha }
                            )
                        }
                    }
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
 * Vista de Fila (Cola de reproducción) estilo Lark Player:
 * mini-cabecera superior con progreso + lista central + 3 píldoras de modo abajo.
 */
@Composable
private fun QueueSubView(
    currentSong: Song,
    queue: List<Song>,
    isPlaying: Boolean,
    shuffleModeEnabled: Boolean,
    repeatMode: Int,
    progress: Float,
    collapseDragModifier: Modifier,
    onBackToArtwork: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onSetRepeatOne: () -> Unit,
    onSetRepeatAll: () -> Unit,
    onSetShuffle: () -> Unit
) {
    val isRepeatOneActive = !shuffleModeEnabled && repeatMode == Player.REPEAT_MODE_ONE
    val isRepeatAllActive = !shuffleModeEnabled && repeatMode != Player.REPEAT_MODE_ONE
    val isShuffleActive = shuffleModeEnabled

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Mini-cabecera superior con canción actual + línea delgada de progreso
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(collapseDragModifier)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onBackToArtwork)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SongArtwork(
                    albumArtUri = currentSong.albumArtUri,
                    cornerRadius = 8.dp,
                    modifier = Modifier.size(44.dp)
                )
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
                        color = Color.White.copy(alpha = 0.68f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onTogglePlayPause) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            // Línea delgada de progreso
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(2.dp)
                        .background(Color.White)
                )
            }
        }

        // Panel central con indicador de cierre hacia abajo, título "Fila" y lista
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black.copy(alpha = 0.24f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onBackToArtwork)
                    .padding(top = 6.dp),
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
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Fila",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${queue.size} pistas",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(
                    items = queue,
                    key = { index, song -> "${song.id}_$index" }
                ) { index, song ->
                    val isCurrent = song.id == currentSong.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isCurrent) Color.White.copy(alpha = 0.14f) else Color.Transparent
                            )
                            .clickable { onSelectQueueIndex(index) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SongArtwork(
                            albumArtUri = song.albumArtUri,
                            showEqualizerOverlay = isCurrent,
                            isPlaying = isPlaying && isCurrent,
                            cornerRadius = 8.dp,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                color = if (isCurrent) LarkBlueAccent else Color.White,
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
                        if (isCurrent) {
                            Icon(
                                imageVector = Icons.Default.Equalizer,
                                contentDescription = null,
                                tint = LarkBlueAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = song.formattedDuration,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.58f)
                            )
                        }
                    }
                }
            }
        }

        // 3 botones píldora horizontales de modo de reproducción anclados abajo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QueueModePillButton(
                icon = Icons.Rounded.RepeatOne,
                label = "Repetir una",
                active = isRepeatOneActive,
                onClick = onSetRepeatOne,
                modifier = Modifier.weight(1f)
            )
            QueueModePillButton(
                icon = Icons.Rounded.Repeat,
                label = "Repetir todo",
                active = isRepeatAllActive,
                onClick = onSetRepeatAll,
                modifier = Modifier.weight(1f)
            )
            QueueModePillButton(
                icon = Icons.Rounded.Shuffle,
                label = "Aleatorio",
                active = isShuffleActive,
                onClick = onSetShuffle,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QueueModePillButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (active) Color.White else Color.White.copy(alpha = 0.12f)
    val contentColor = if (active) Color(0xFF0E171E) else Color.White.copy(alpha = 0.88f)

    Row(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(21.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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
    rootExpandedOrigin: Offset,
    onArtworkRectChanged: (ArtworkRect) -> Unit,
    onArtworkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
        modifier = modifier,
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
    albumArtUri: String?,
    iconSizeFraction: Float = 0.42f
) {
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
        if (!albumArtUri.isNullOrBlank()) {
            AsyncImage(
                model = albumArtUri,
                contentDescription = "Carátula del álbum",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun EqualizerPanelView(
    equalizerState: EqualizerUiState,
    onSetEnabled: (Boolean) -> Unit,
    onSelectPreset: (EqualizerPreset) -> Unit,
    onSetBandLevel: (Int, Int) -> Unit,
    onSetBassBoost: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.Black.copy(alpha = 0.24f))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Ecualizador y Efectos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = if (equalizerState.enabled) {
                        "Preajuste: ${equalizerState.preset.label}"
                    } else {
                        "Desactivado (activa para ajustar bandas)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (equalizerState.enabled) LarkBlueAccent else Color.White.copy(alpha = 0.72f)
                )
            }

            Switch(
                checked = equalizerState.enabled,
                onCheckedChange = onSetEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF06131C),
                    checkedTrackColor = LarkBlueAccent,
                    uncheckedThumbColor = LarkTextSecondary,
                    uncheckedTrackColor = LarkSurfaceElevated
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(EqualizerPreset.entries) { preset ->
                val selected = equalizerState.preset == preset && equalizerState.enabled
                FilterChip(
                    selected = selected,
                    onClick = { onSelectPreset(preset) },
                    label = {
                        Text(
                            text = preset.label,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.White.copy(alpha = 0.12f),
                        labelColor = Color.White.copy(alpha = 0.8f),
                        selectedContainerColor = LarkBlueAccent,
                        selectedLabelColor = Color(0xFF06131C)
                    ),
                    border = null
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            equalizerState.bands.forEach { band ->
                val minLevel = band.minLevelMillibels.toFloat()
                val maxLevel = band.maxLevelMillibels.toFloat().coerceAtLeast(minLevel + 100f)
                val dbValue = band.levelMillibels / 100
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = band.formattedFrequency,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = String.format(Locale.US, "%+d dB", dbValue),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (equalizerState.enabled) LarkBlueAccent else Color.White.copy(alpha = 0.65f)
                        )
                    }

                    Slider(
                        value = band.levelMillibels.toFloat().coerceIn(minLevel, maxLevel),
                        onValueChange = { newValue ->
                            onSetBandLevel(band.index, newValue.toInt())
                        },
                        valueRange = minLevel..maxLevel,
                        enabled = equalizerState.enabled,
                        colors = SliderDefaults.colors(
                            thumbColor = LarkBlueAccent,
                            activeTrackColor = LarkBlueAccent,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        )
                    )
                }
            }

            val bassPercent = (equalizerState.bassBoostStrength / 10).coerceIn(0, 100)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Refuerzo de graves (Bass Boost)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = "$bassPercent%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (equalizerState.enabled) LarkBlueAccent else Color.White.copy(alpha = 0.65f)
                    )
                }

                Slider(
                    value = equalizerState.bassBoostStrength.toFloat().coerceIn(0f, 1000f),
                    onValueChange = { newValue ->
                        onSetBassBoost(newValue.toInt())
                    },
                    valueRange = 0f..1000f,
                    enabled = equalizerState.enabled,
                    colors = SliderDefaults.colors(
                        thumbColor = LarkBlueAccent,
                        activeTrackColor = LarkBlueAccent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                    )
                )
            }
        }
    }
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
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
