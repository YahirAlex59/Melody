package com.example.melody.ui.library

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.melody.ui.player.listArtworkMemoryCacheKey
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import com.example.melody.domain.model.AlbumGroup
import com.example.melody.domain.model.ArtistGroup
import com.example.melody.domain.model.FolderGroup
import com.example.melody.domain.model.GroupSortOption
import com.example.melody.domain.model.LibraryTab
import com.example.melody.domain.model.Playlist
import com.example.melody.domain.model.SmartPlaylistType
import com.example.melody.domain.model.Song
import com.example.melody.domain.model.SongItemSize
import com.example.melody.domain.model.SortOption
import com.example.melody.domain.model.VisualizerStyle
import com.example.melody.ui.theme.LarkBackgroundDark
import com.example.melody.ui.theme.LarkBlueAccent
import com.example.melody.ui.theme.LarkSurfaceDark
import com.example.melody.ui.theme.LarkSurfaceElevated
import com.example.melody.ui.theme.LarkTextSecondary
import com.example.melody.ui.viewmodel.PlayerUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    uiState: PlayerUiState,
    onPermissionResult: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSortOptionChange: (SortOption) -> Unit,
    onToggleSortDirection: () -> Unit = {},
    onGroupSortOptionChange: (GroupSortOption) -> Unit = {},
    onToggleGroupSortDirection: () -> Unit = {},
    onSelectTab: (LibraryTab) -> Unit,
    onSongClick: (Song, List<Song>) -> Unit,
    onPlayNext: (Song) -> Unit = {},
    onToggleFavorite: (Long) -> Unit,
    onHideSong: (Long) -> Unit = {},
    onUnhideSong: (Long) -> Unit = {},
    onRestoreAllHiddenSongs: () -> Unit = {},
    onAddSongToPlaylist: (Long, Long) -> Unit,
    onCreatePlaylistAndAddSong: (String, Long) -> Unit,
    onCreatePlaylist: (String) -> Unit = {},
    onDeletePlaylist: (Long) -> Unit = {},
    onRemoveSongFromPlaylist: (Long, Long) -> Unit = { _, _ -> },
    onSaveSongMetadata: (Long, String, String, String) -> Unit = { _, _, _, _ -> },
    onResetSongMetadata: (Long) -> Unit = {},
    onSetVisualizerStyle: (VisualizerStyle) -> Unit = {},
    onSetSongItemSize: (SongItemSize) -> Unit = {},
    bottomContentPadding: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        onPermissionResult(isGranted)
    }

    LaunchedEffect(Unit) {
        if (!uiState.hasPermission) {
            permissionLauncher.launch(permissionToRequest)
        }
    }

    var isSearchVisible by rememberSaveable { mutableStateOf(false) }
    var showSortBottomSheet by rememberSaveable { mutableStateOf(false) }
    var showSettingsDialog by rememberSaveable { mutableStateOf(false) }

    var songTargetForBottomSheet by remember { mutableStateOf<Song?>(null) }
    var songTargetPlaylistContextId by remember { mutableStateOf<Long?>(null) }
    var songTargetForPlaylist by remember { mutableStateOf<Song?>(null) }
    var songTargetForInfo by remember { mutableStateOf<Song?>(null) }
    var songTargetForEdit by remember { mutableStateOf<Song?>(null) }
    var showCreatePlaylistDialog by rememberSaveable { mutableStateOf(false) }

    // Estados de selección para vistas de detalle (Carpetas, Artistas, Álbumes, Playlists y Smart Playlists)
    var selectedFolderPath by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedArtistName by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedAlbumName by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedPlaylistId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedSmartPlaylistId by rememberSaveable { mutableStateOf<String?>(null) }

    val tabs = LibraryTab.entries
    val activeTab = uiState.selectedLibraryTab
    val initialPage = remember { tabs.indexOf(activeTab).coerceAtLeast(0) }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()
    val currentSelectedTab by rememberUpdatedState(activeTab)

    val activeFolder = uiState.folders.find { it.folderPath == selectedFolderPath }
    val activeArtist = uiState.artists.find { it.artistName == selectedArtistName }
    val activeAlbum = uiState.albums.find { it.albumName == selectedAlbumName }
    val activeSmartPlaylist = SmartPlaylistType.entries.find { it.id == selectedSmartPlaylistId }
    val activePlaylist = uiState.playlists.find { it.id == selectedPlaylistId }

    val isShowingDetail = when (activeTab) {
        LibraryTab.FOLDERS -> activeFolder != null
        LibraryTab.ARTISTS -> activeArtist != null
        LibraryTab.ALBUMS -> activeAlbum != null
        LibraryTab.PLAYLISTS -> activeSmartPlaylist != null || activePlaylist != null
        LibraryTab.SONGS -> false
    }

    // Sincronización bidireccional: deslizar HorizontalPager -> actualizar pestaña activa
    LaunchedEffect(pagerState.settledPage) {
        val settledTab = tabs[pagerState.settledPage]
        if (settledTab != currentSelectedTab) {
            selectedFolderPath = null
            selectedArtistName = null
            selectedAlbumName = null
            selectedPlaylistId = null
            selectedSmartPlaylistId = null
            onSelectTab(settledTab)
        }
    }

    // Sincronización ante cambios externos de selectedLibraryTab sin provocar bucles
    LaunchedEffect(activeTab) {
        val targetIndex = tabs.indexOf(activeTab)
        if (targetIndex >= 0 && pagerState.settledPage != targetIndex && !pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage(targetIndex)
        }
    }

    val isGroupRootView = (activeTab == LibraryTab.FOLDERS && selectedFolderPath == null) ||
        (activeTab == LibraryTab.ARTISTS && selectedArtistName == null) ||
        (activeTab == LibraryTab.ALBUMS && selectedAlbumName == null)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LarkBackgroundDark)
    ) {
        // Cabecera compacta estilo MainHeadView de Lark Player
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "Música",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "(${uiState.filteredSongs.size})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LarkTextSecondary,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        isSearchVisible = !isSearchVisible
                        if (!isSearchVisible && uiState.searchQuery.isNotEmpty()) {
                            onSearchQueryChange("")
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = if (isSearchVisible || uiState.searchQuery.isNotEmpty()) {
                            LarkBlueAccent
                        } else {
                            Color.White
                        }
                    )
                }

                IconButton(onClick = { showSortBottomSheet = true }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Sort,
                        contentDescription = "Ordenar",
                        tint = Color.White
                    )
                }

                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Actualizar biblioteca",
                        tint = Color.White
                    )
                }

                Box {
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Ajustes y canciones ocultas",
                            tint = if (uiState.hiddenSongs.isNotEmpty()) LarkBlueAccent else Color.White
                        )
                    }
                    if (uiState.hiddenSongs.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 8.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(LarkBlueAccent)
                        )
                    }
                }
            }
        }

        // Barra de búsqueda desplegable animada
        AnimatedVisibility(
            visible = isSearchVisible,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                placeholder = {
                    Text(
                        text = "Buscar canciones, artistas, álbumes o carpetas...",
                        color = LarkTextSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = LarkBlueAccent
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                onSearchQueryChange("")
                            } else {
                                isSearchVisible = false
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Cerrar búsqueda",
                            tint = LarkTextSecondary
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp)
            )
        }

        // Sub-navegación horizontal con píldora deslizante en tiempo real estilo Lark Player:
        // Canciones | Playlists | Carpetas | Artistas | Álbumes
        SlidingLibraryTabBar(
            tabs = tabs,
            activeTab = activeTab,
            pagerState = pagerState,
            onTabSelected = { index, tab ->
                selectedFolderPath = null
                selectedArtistName = null
                selectedAlbumName = null
                selectedPlaylistId = null
                selectedSmartPlaylistId = null
                onSelectTab(tab)
                coroutineScope.launch {
                    pagerState.animateScrollToPage(index)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        // Contenido principal según estado y navegación por deslizamiento (HorizontalPager)
        when {
            !uiState.hasPermission -> {
                PermissionRequiredState(
                    onRequestPermission = { permissionLauncher.launch(permissionToRequest) }
                )
            }

            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = LarkBlueAccent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Escaneando biblioteca musical...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LarkTextSecondary
                        )
                    }
                }
            }

            else -> {
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = !isShowingDetail,
                    beyondViewportPageCount = 1,
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (tabs[page]) {
                        LibraryTab.SONGS -> {
                            when {
                                uiState.allSongs.isEmpty() -> {
                                    EmptyLibraryState(
                                        isSearching = false,
                                        onRefresh = onRefresh
                                    )
                                }

                                uiState.filteredSongs.isEmpty() -> {
                                    EmptyLibraryState(
                                        isSearching = uiState.searchQuery.isNotBlank(),
                                        onRefresh = onRefresh
                                    )
                                }

                                else -> {
                                    SongsListContent(
                                        songs = uiState.filteredSongs,
                                        favoriteIds = uiState.favoriteSongIds,
                                        currentSong = uiState.currentSong,
                                        isPlaying = uiState.isPlaying,
                                        songItemSize = uiState.songItemSize,
                                        bottomContentPadding = bottomContentPadding,
                                        onSongClick = { song -> onSongClick(song, uiState.filteredSongs) },
                                        onToggleFavorite = onToggleFavorite,
                                        onOpenSongMenu = { song ->
                                            songTargetPlaylistContextId = null
                                            songTargetForBottomSheet = song
                                        }
                                    )
                                }
                            }
                        }

                        LibraryTab.FOLDERS -> {
                            when {
                                uiState.allSongs.isEmpty() -> {
                                    EmptyLibraryState(
                                        isSearching = false,
                                        onRefresh = onRefresh
                                    )
                                }

                                activeFolder != null -> {
                                    BackHandler(enabled = activeTab == LibraryTab.FOLDERS) {
                                        selectedFolderPath = null
                                    }
                                    GroupSongsDetailView(
                                        title = activeFolder.folderName,
                                        subtitle = "${activeFolder.songCount} canciones • ${activeFolder.folderPath}",
                                        songs = activeFolder.songs,
                                        favoriteIds = uiState.favoriteSongIds,
                                        currentSong = uiState.currentSong,
                                        isPlaying = uiState.isPlaying,
                                        songItemSize = uiState.songItemSize,
                                        onBack = { selectedFolderPath = null },
                                        onPlayAll = {
                                            if (activeFolder.songs.isNotEmpty()) {
                                                onSongClick(activeFolder.songs.first(), activeFolder.songs)
                                            }
                                        },
                                        bottomContentPadding = bottomContentPadding,
                                        onSongClick = { song -> onSongClick(song, activeFolder.songs) },
                                        onToggleFavorite = onToggleFavorite,
                                        onOpenSongMenu = { song ->
                                            songTargetPlaylistContextId = null
                                            songTargetForBottomSheet = song
                                        }
                                    )
                                }

                                else -> {
                                    FoldersListContent(
                                        folders = uiState.folders,
                                        bottomContentPadding = bottomContentPadding,
                                        onFolderClick = { folder -> selectedFolderPath = folder.folderPath },
                                        onPlayFolder = { folder ->
                                            if (folder.songs.isNotEmpty()) {
                                                onSongClick(folder.songs.first(), folder.songs)
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        LibraryTab.ARTISTS -> {
                            when {
                                uiState.allSongs.isEmpty() -> {
                                    EmptyLibraryState(
                                        isSearching = false,
                                        onRefresh = onRefresh
                                    )
                                }

                                activeArtist != null -> {
                                    BackHandler(enabled = activeTab == LibraryTab.ARTISTS) {
                                        selectedArtistName = null
                                    }
                                    GroupSongsDetailView(
                                        title = activeArtist.artistName,
                                        subtitle = "${activeArtist.songCount} canciones",
                                        songs = activeArtist.songs,
                                        favoriteIds = uiState.favoriteSongIds,
                                        currentSong = uiState.currentSong,
                                        isPlaying = uiState.isPlaying,
                                        songItemSize = uiState.songItemSize,
                                        onBack = { selectedArtistName = null },
                                        onPlayAll = {
                                            if (activeArtist.songs.isNotEmpty()) {
                                                onSongClick(activeArtist.songs.first(), activeArtist.songs)
                                            }
                                        },
                                        bottomContentPadding = bottomContentPadding,
                                        onSongClick = { song -> onSongClick(song, activeArtist.songs) },
                                        onToggleFavorite = onToggleFavorite,
                                        onOpenSongMenu = { song ->
                                            songTargetPlaylistContextId = null
                                            songTargetForBottomSheet = song
                                        }
                                    )
                                }

                                else -> {
                                    ArtistsListContent(
                                        artists = uiState.artists,
                                        bottomContentPadding = bottomContentPadding,
                                        onArtistClick = { artist -> selectedArtistName = artist.artistName },
                                        onPlayArtist = { artist ->
                                            if (artist.songs.isNotEmpty()) {
                                                onSongClick(artist.songs.first(), artist.songs)
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        LibraryTab.ALBUMS -> {
                            when {
                                uiState.allSongs.isEmpty() -> {
                                    EmptyLibraryState(
                                        isSearching = false,
                                        onRefresh = onRefresh
                                    )
                                }

                                activeAlbum != null -> {
                                    BackHandler(enabled = activeTab == LibraryTab.ALBUMS) {
                                        selectedAlbumName = null
                                    }
                                    GroupSongsDetailView(
                                        title = activeAlbum.albumName,
                                        subtitle = "${activeAlbum.artistName} • ${activeAlbum.songCount} canciones",
                                        songs = activeAlbum.songs,
                                        favoriteIds = uiState.favoriteSongIds,
                                        currentSong = uiState.currentSong,
                                        isPlaying = uiState.isPlaying,
                                        songItemSize = uiState.songItemSize,
                                        onBack = { selectedAlbumName = null },
                                        onPlayAll = {
                                            if (activeAlbum.songs.isNotEmpty()) {
                                                onSongClick(activeAlbum.songs.first(), activeAlbum.songs)
                                            }
                                        },
                                        bottomContentPadding = bottomContentPadding,
                                        onSongClick = { song -> onSongClick(song, activeAlbum.songs) },
                                        onToggleFavorite = onToggleFavorite,
                                        onOpenSongMenu = { song ->
                                            songTargetPlaylistContextId = null
                                            songTargetForBottomSheet = song
                                        }
                                    )
                                }

                                else -> {
                                    AlbumsListContent(
                                        albums = uiState.albums,
                                        bottomContentPadding = bottomContentPadding,
                                        onAlbumClick = { album -> selectedAlbumName = album.albumName },
                                        onPlayAlbum = { album ->
                                            if (album.songs.isNotEmpty()) {
                                                onSongClick(album.songs.first(), album.songs)
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        LibraryTab.PLAYLISTS -> {
                            when {
                                activeSmartPlaylist != null -> {
                                    BackHandler(enabled = activeTab == LibraryTab.PLAYLISTS) {
                                        selectedSmartPlaylistId = null
                                    }
                                    val smartSongs = when (activeSmartPlaylist) {
                                        SmartPlaylistType.FAVORITES -> uiState.favoriteSongs
                                        SmartPlaylistType.MOST_PLAYED -> uiState.mostPlayedSongs
                                        SmartPlaylistType.RECENTLY_PLAYED -> uiState.recentlyPlayedSongs
                                        SmartPlaylistType.WITH_LYRICS -> uiState.songsWithLyrics
                                    }
                                    GroupSongsDetailView(
                                        title = activeSmartPlaylist.title,
                                        subtitle = "${smartSongs.size} canciones • ${activeSmartPlaylist.subtitle}",
                                        songs = smartSongs,
                                        favoriteIds = uiState.favoriteSongIds,
                                        currentSong = uiState.currentSong,
                                        isPlaying = uiState.isPlaying,
                                        songItemSize = uiState.songItemSize,
                                        onBack = { selectedSmartPlaylistId = null },
                                        onPlayAll = {
                                            if (smartSongs.isNotEmpty()) {
                                                onSongClick(smartSongs.first(), smartSongs)
                                            }
                                        },
                                        bottomContentPadding = bottomContentPadding,
                                        onSongClick = { song -> onSongClick(song, smartSongs) },
                                        onToggleFavorite = onToggleFavorite,
                                        onOpenSongMenu = { song ->
                                            songTargetPlaylistContextId = null
                                            songTargetForBottomSheet = song
                                        }
                                    )
                                }

                                activePlaylist != null -> {
                                    BackHandler(enabled = activeTab == LibraryTab.PLAYLISTS) {
                                        selectedPlaylistId = null
                                    }
                                    GroupSongsDetailView(
                                        title = activePlaylist.name,
                                        subtitle = "${activePlaylist.songs.size} canciones en la playlist",
                                        songs = activePlaylist.songs,
                                        favoriteIds = uiState.favoriteSongIds,
                                        currentSong = uiState.currentSong,
                                        isPlaying = uiState.isPlaying,
                                        songItemSize = uiState.songItemSize,
                                        onBack = { selectedPlaylistId = null },
                                        onPlayAll = {
                                            if (activePlaylist.songs.isNotEmpty()) {
                                                onSongClick(activePlaylist.songs.first(), activePlaylist.songs)
                                            }
                                        },
                                        bottomContentPadding = bottomContentPadding,
                                        onSongClick = { song -> onSongClick(song, activePlaylist.songs) },
                                        onToggleFavorite = onToggleFavorite,
                                        onOpenSongMenu = { song ->
                                            songTargetPlaylistContextId = activePlaylist.id
                                            songTargetForBottomSheet = song
                                        }
                                    )
                                }

                                else -> {
                                    PlaylistsTabContent(
                                        favoriteSongs = uiState.favoriteSongs,
                                        mostPlayedSongs = uiState.mostPlayedSongs,
                                        recentlyPlayedSongs = uiState.recentlyPlayedSongs,
                                        songsWithLyrics = uiState.songsWithLyrics,
                                        playlists = uiState.playlists,
                                        bottomContentPadding = bottomContentPadding,
                                        onSmartPlaylistClick = { type -> selectedSmartPlaylistId = type.id },
                                        onPlaySmartPlaylist = { songs ->
                                            if (songs.isNotEmpty()) {
                                                onSongClick(songs.first(), songs)
                                            }
                                        },
                                        onCreatePlaylistClick = { showCreatePlaylistDialog = true },
                                        onPlaylistClick = { playlist -> selectedPlaylistId = playlist.id },
                                        onPlayPlaylist = { playlist ->
                                            if (playlist.songs.isNotEmpty()) {
                                                onSongClick(playlist.songs.first(), playlist.songs)
                                            }
                                        },
                                        onDeletePlaylist = onDeletePlaylist
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // SortBottomSheet contextual inspirado en SortBottomSheetFragment de Lark Player
    if (showSortBottomSheet) {
        SortBottomSheet(
            isGroupRootView = isGroupRootView,
            activeTab = activeTab,
            songSortOption = uiState.sortOption,
            songSortAscending = uiState.sortAscending,
            groupSortOption = uiState.groupSortOption,
            groupSortAscending = uiState.groupSortAscending,
            onDismiss = { showSortBottomSheet = false },
            onSelectSongSort = { option ->
                onSortOptionChange(option)
                showSortBottomSheet = false
            },
            onToggleSongSortDirection = onToggleSortDirection,
            onSelectGroupSort = { option ->
                onGroupSortOptionChange(option)
                showSortBottomSheet = false
            },
            onToggleGroupSortDirection = onToggleGroupSortDirection
        )
    }

    // Menú contextual de canción (pulsación larga 1s) estilo BottomSheetFragment (o.vx7) de Lark Player
    songTargetForBottomSheet?.let { song ->
        val isFav = uiState.favoriteSongIds.contains(song.id)
        val playlistCtxId = songTargetPlaylistContextId
        SongActionsBottomSheet(
            song = song,
            isFavorite = isFav,
            playCount = uiState.playbackStats[song.id]?.playCount ?: 0,
            onDismiss = { songTargetForBottomSheet = null },
            onToggleFavorite = { onToggleFavorite(song.id) },
            onPlayNext = {
                onPlayNext(song)
                Toast.makeText(
                    context,
                    "Se reproducirá a continuación: ${song.title}",
                    Toast.LENGTH_SHORT
                ).show()
                songTargetForBottomSheet = null
            },
            onAddToPlaylist = {
                songTargetForBottomSheet = null
                songTargetForPlaylist = song
            },
            onShareSong = {
                songTargetForBottomSheet = null
                shareSongAudio(context, song)
            },
            onShowSongInfo = {
                songTargetForBottomSheet = null
                songTargetForInfo = song
            },
            onEditSongMetadata = {
                songTargetForBottomSheet = null
                songTargetForEdit = song
            },
            onHideSong = {
                onHideSong(song.id)
                Toast.makeText(
                    context,
                    "Canción ocultada (puedes restaurarla en el icono de Ajustes)",
                    Toast.LENGTH_SHORT
                ).show()
                songTargetForBottomSheet = null
            },
            onRemoveFromPlaylist = playlistCtxId?.let { plId ->
                {
                    onRemoveSongFromPlaylist(plId, song.id)
                    songTargetForBottomSheet = null
                }
            }
        )
    }

    songTargetForPlaylist?.let { targetSong ->
        AddToPlaylistDialog(
            song = targetSong,
            playlists = uiState.playlists,
            onDismiss = { songTargetForPlaylist = null },
            onSelectPlaylist = { playlistId ->
                onAddSongToPlaylist(playlistId, targetSong.id)
                songTargetForPlaylist = null
            },
            onCreateNewPlaylist = { newName ->
                onCreatePlaylistAndAddSong(newName, targetSong.id)
                songTargetForPlaylist = null
            }
        )
    }

    songTargetForInfo?.let { infoSong ->
        val latestSong = uiState.allSongs.find { it.id == infoSong.id } ?: infoSong
        val stats = uiState.playbackStats[latestSong.id]
        SongInfoDialog(
            song = latestSong,
            playCount = stats?.playCount ?: 0,
            onEditMetadata = {
                songTargetForInfo = null
                songTargetForEdit = latestSong
            },
            onDismiss = { songTargetForInfo = null }
        )
    }

    songTargetForEdit?.let { targetEditSong ->
        val latestSong = uiState.allSongs.find { it.id == targetEditSong.id } ?: targetEditSong
        val originalSong = uiState.rawSongs.find { it.id == targetEditSong.id } ?: latestSong
        val hasOverride = uiState.metadataOverrides.containsKey(latestSong.id)
        MediaInfoEditDialog(
            song = latestSong,
            originalSong = originalSong,
            hasCustomOverride = hasOverride,
            onSave = { title, artist, album ->
                onSaveSongMetadata(latestSong.id, title, artist, album)
                Toast.makeText(context, "Etiquetas actualizadas", Toast.LENGTH_SHORT).show()
                songTargetForEdit = null
            },
            onResetOriginal = {
                onResetSongMetadata(latestSong.id)
                Toast.makeText(context, "Etiquetas originales restauradas", Toast.LENGTH_SHORT).show()
                songTargetForEdit = null
            },
            onDismiss = { songTargetForEdit = null }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            currentSongItemSize = uiState.songItemSize,
            onSelectSongItemSize = onSetSongItemSize,
            currentVisualizerStyle = uiState.visualizerStyle,
            onSelectVisualizerStyle = onSetVisualizerStyle,
            hiddenSongs = uiState.hiddenSongs,
            totalSongsCount = uiState.allSongs.size,
            onUnhideSong = onUnhideSong,
            onRestoreAll = onRestoreAllHiddenSongs,
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showCreatePlaylistDialog) {
        var newName by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            containerColor = LarkSurfaceElevated,
            title = { Text("Nueva lista de reproducción", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text("Nombre de la lista") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreatePlaylist(newName.trim())
                        showCreatePlaylistDialog = false
                    },
                    enabled = newName.isNotBlank()
                ) {
                    Text("Crear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

fun shareSongAudio(context: Context, song: Song) {
    try {
        val uri = Uri.parse(song.contentUri)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "audio/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TITLE, song.title)
            putExtra(Intent.EXTRA_TEXT, "${song.title} - ${song.artist}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(shareIntent, "Compartir ${song.title}")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (e: Exception) {
        Toast.makeText(context, "No se pudo compartir el archivo de audio", Toast.LENGTH_SHORT).show()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortBottomSheet(
    isGroupRootView: Boolean,
    activeTab: LibraryTab,
    songSortOption: SortOption,
    songSortAscending: Boolean,
    groupSortOption: GroupSortOption,
    groupSortAscending: Boolean,
    onDismiss: () -> Unit,
    onSelectSongSort: (SortOption) -> Unit,
    onToggleSongSortDirection: () -> Unit,
    onSelectGroupSort: (GroupSortOption) -> Unit,
    onToggleGroupSortDirection: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LarkSurfaceElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isGroupRootView) {
                        "Ordenar ${activeTab.label.lowercase()}"
                    } else {
                        "Ordenar canciones"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                val isAscending = if (isGroupRootView) groupSortAscending else songSortAscending
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (isGroupRootView) onToggleGroupSortDirection()
                            else onToggleSongSortDirection()
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = LarkSurfaceDark
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isAscending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = LarkBlueAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAscending) "Ascendente" else "Descendente",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = LarkBlueAccent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = LarkSurfaceDark)
            Spacer(modifier = Modifier.height(6.dp))

            if (isGroupRootView) {
                GroupSortOption.entries.forEach { option ->
                    val selected = option == groupSortOption
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectGroupSort(option) }
                            .padding(vertical = 14.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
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
            } else {
                SortOption.entries.forEach { option ->
                    val selected = option == songSortOption
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectSongSort(option) }
                            .padding(vertical = 14.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SongActionsBottomSheet(
    song: Song,
    isFavorite: Boolean,
    playCount: Int,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onShareSong: () -> Unit,
    onShowSongInfo: () -> Unit,
    onEditSongMetadata: () -> Unit,
    onHideSong: () -> Unit,
    onRemoveFromPlaylist: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LarkSurfaceElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            // Cabecera tipo SheetHeaderBean de BottomSheetFragment en Lark Player
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SongArtwork(
                    albumArtUri = song.albumArtUri,
                    modifier = Modifier.size(52.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${song.artist} • ${song.album}" + if (playCount > 0) " • $playCount repr." else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = LarkTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (isFavorite) MaterialTheme.colorScheme.error else LarkTextSecondary
                    )
                }
                IconButton(onClick = onEditSongMetadata) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar etiquetas",
                        tint = LarkBlueAccent
                    )
                }
                IconButton(onClick = onShowSongInfo) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Información de la canción",
                        tint = LarkBlueAccent
                    )
                }
            }

            HorizontalDivider(
                color = LarkSurfaceDark,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            BottomSheetActionRow(
                icon = Icons.AutoMirrored.Filled.PlaylistPlay,
                label = "Reproducir siguiente",
                onClick = onPlayNext
            )

            BottomSheetActionRow(
                icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                label = "Añadir a lista de reproducción",
                onClick = onAddToPlaylist
            )

            BottomSheetActionRow(
                icon = Icons.Default.Edit,
                label = "Editar etiquetas (Título, Artista, Álbum)",
                onClick = onEditSongMetadata
            )

            BottomSheetActionRow(
                icon = Icons.Default.Share,
                label = "Compartir canción",
                onClick = onShareSong
            )

            HorizontalDivider(
                color = LarkSurfaceDark,
                modifier = Modifier.padding(vertical = 6.dp, horizontal = 20.dp)
            )

            BottomSheetActionRow(
                icon = Icons.Default.VisibilityOff,
                label = "Ocultar de la biblioteca",
                onClick = onHideSong
            )

            if (onRemoveFromPlaylist != null) {
                BottomSheetActionRow(
                    icon = Icons.Default.RemoveCircleOutline,
                    label = "Quitar de esta playlist",
                    tint = MaterialTheme.colorScheme.error,
                    onClick = onRemoveFromPlaylist
                )
            }
        }
    }
}

@Composable
private fun BottomSheetActionRow(
    icon: ImageVector,
    label: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (tint == Color.White) LarkBlueAccent else tint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = tint,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SlidingLibraryTabBar(
    tabs: List<LibraryTab>,
    activeTab: LibraryTab,
    pagerState: PagerState,
    onTabSelected: (Int, LibraryTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val horizontalPaddingPx = with(density) { 16.dp.toPx() }
    val tabBounds = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    var viewportWidthPx by remember { mutableIntStateOf(0) }

    val rawProgress = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
        .coerceIn(0f, tabs.lastIndex.toFloat().coerceAtLeast(0f))

    // Auto-scroll suave para mantener visible y centrada la pestaña activa
    LaunchedEffect(pagerState.currentPage, activeTab, viewportWidthPx) {
        val targetIndex = tabs.indexOf(activeTab).takeIf { it >= 0 } ?: pagerState.currentPage
        val bounds = tabBounds[targetIndex] ?: return@LaunchedEffect
        if (viewportWidthPx <= 0) return@LaunchedEffect
        val tabCenterX = bounds.first + bounds.second / 2f + horizontalPaddingPx
        val desiredScroll = (tabCenterX - viewportWidthPx / 2f)
            .roundToInt()
            .coerceIn(0, scrollState.maxValue)
        scrollState.animateScrollTo(desiredScroll)
    }

    Box(
        modifier = modifier
            .onSizeChanged { viewportWidthPx = it.width }
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.drawBehind {
                val lowerIndex = floor(rawProgress).toInt().coerceIn(0, tabs.lastIndex)
                val upperIndex = ceil(rawProgress).toInt().coerceIn(0, tabs.lastIndex)
                val lowerBounds = tabBounds[lowerIndex]
                val upperBounds = tabBounds[upperIndex] ?: lowerBounds
                if (lowerBounds != null && upperBounds != null) {
                    val fraction = (rawProgress - lowerIndex).coerceIn(0f, 1f)
                    val pillX = lerp(lowerBounds.first, upperBounds.first, fraction)
                    val pillWidth = lerp(lowerBounds.second, upperBounds.second, fraction)
                    drawRoundRect(
                        color = LarkBlueAccent,
                        topLeft = Offset(pillX, 0f),
                        size = Size(pillWidth, size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    )
                }
            },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val proximity = (1f - abs(rawProgress - index)).coerceIn(0f, 1f)
                val textColor = lerpColor(LarkTextSecondary, Color.White, proximity)
                val fontWeight = if (proximity >= 0.5f) FontWeight.Bold else FontWeight.Medium

                Box(
                    modifier = Modifier
                        .onGloballyPositioned { coords ->
                            tabBounds[index] = coords.positionInParent().x to coords.size.width.toFloat()
                        }
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onTabSelected(index, tab) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = fontWeight,
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun SongsListContent(
    songs: List<Song>,
    favoriteIds: Set<Long>,
    currentSong: Song?,
    isPlaying: Boolean,
    songItemSize: SongItemSize = SongItemSize.LARGE,
    bottomContentPadding: Dp = 0.dp,
    onSongClick: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onOpenSongMenu: (Song) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = bottomContentPadding + 24.dp)
    ) {
        items(
            items = songs,
            key = { it.id }
        ) { song ->
            val isFavorite = favoriteIds.contains(song.id)
            val isCurrentSong = currentSong?.id == song.id
            SongRowItem(
                song = song,
                isFavorite = isFavorite,
                isCurrentSong = isCurrentSong,
                isPlaying = isPlaying && isCurrentSong,
                songItemSize = songItemSize,
                onClick = { onSongClick(song) },
                onToggleFavorite = { onToggleFavorite(song.id) },
                onLongPress = { onOpenSongMenu(song) }
            )
        }
    }
}

@Composable
private fun FoldersListContent(
    folders: List<FolderGroup>,
    bottomContentPadding: Dp = 0.dp,
    onFolderClick: (FolderGroup) -> Unit,
    onPlayFolder: (FolderGroup) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomContentPadding + 24.dp)
    ) {
        items(
            items = folders,
            key = { it.folderPath }
        ) { folder ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onFolderClick(folder) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    color = LarkSurfaceDark
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = null,
                            tint = LarkBlueAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder.folderName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${folder.songCount} canciones • ${folder.folderPath}",
                        style = MaterialTheme.typography.bodySmall,
                        color = LarkTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = { onPlayFolder(folder) }) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Reproducir carpeta",
                        tint = LarkBlueAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun ArtistsListContent(
    artists: List<ArtistGroup>,
    bottomContentPadding: Dp = 0.dp,
    onArtistClick: (ArtistGroup) -> Unit,
    onPlayArtist: (ArtistGroup) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomContentPadding + 24.dp)
    ) {
        items(
            items = artists,
            key = { it.artistName }
        ) { artist ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onArtistClick(artist) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                    color = LarkSurfaceDark
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = LarkBlueAccent,
                            modifier = Modifier.size(26.dp)
                        )
                        if (!artist.coverArtUri.isNullOrBlank()) {
                            AsyncImage(
                                model = artist.coverArtUri,
                                contentDescription = artist.artistName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = artist.artistName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${artist.songCount} canciones",
                        style = MaterialTheme.typography.bodySmall,
                        color = LarkTextSecondary
                    )
                }

                IconButton(onClick = { onPlayArtist(artist) }) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Reproducir artista",
                        tint = LarkBlueAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumsListContent(
    albums: List<AlbumGroup>,
    bottomContentPadding: Dp = 0.dp,
    onAlbumClick: (AlbumGroup) -> Unit,
    onPlayAlbum: (AlbumGroup) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomContentPadding + 24.dp)
    ) {
        items(
            items = albums,
            key = { it.albumName }
        ) { album ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAlbumClick(album) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SongArtwork(
                    albumArtUri = album.albumArtUri,
                    modifier = Modifier.size(52.dp)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = album.albumName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${album.artistName} • ${album.songCount} canciones",
                        style = MaterialTheme.typography.bodySmall,
                        color = LarkTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = { onPlayAlbum(album) }) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Reproducir álbum",
                        tint = LarkBlueAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistsTabContent(
    favoriteSongs: List<Song>,
    mostPlayedSongs: List<Song>,
    recentlyPlayedSongs: List<Song>,
    songsWithLyrics: List<Song>,
    playlists: List<Playlist>,
    bottomContentPadding: Dp = 0.dp,
    onSmartPlaylistClick: (SmartPlaylistType) -> Unit,
    onPlaySmartPlaylist: (List<Song>) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onPlayPlaylist: (Playlist) -> Unit,
    onDeletePlaylist: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomContentPadding + 24.dp)
    ) {
        item(key = "smart_playlists_section_header") {
            Text(
                text = "Listas inteligentes",
                style = MaterialTheme.typography.labelLarge,
                color = LarkTextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        // 1. Favoritos (LikedPlaylistFragment)
        item(key = "smart_favorites") {
            SmartPlaylistRow(
                title = SmartPlaylistType.FAVORITES.title,
                subtitle = "${favoriteSongs.size} canciones",
                icon = Icons.Default.Favorite,
                iconTint = Color(0xFFFF5252),
                coverUri = favoriteSongs.firstOrNull()?.albumArtUri,
                onClick = { onSmartPlaylistClick(SmartPlaylistType.FAVORITES) },
                onPlay = { onPlaySmartPlaylist(favoriteSongs) },
                canPlay = favoriteSongs.isNotEmpty()
            )
        }

        // 2. Más reproducidas (OfficialPlaylistFragment - mostly)
        item(key = "smart_most_played") {
            SmartPlaylistRow(
                title = SmartPlaylistType.MOST_PLAYED.title,
                subtitle = "${mostPlayedSongs.size} canciones",
                icon = Icons.Default.LocalFireDepartment,
                iconTint = Color(0xFFFF9800),
                coverUri = mostPlayedSongs.firstOrNull()?.albumArtUri,
                onClick = { onSmartPlaylistClick(SmartPlaylistType.MOST_PLAYED) },
                onPlay = { onPlaySmartPlaylist(mostPlayedSongs) },
                canPlay = mostPlayedSongs.isNotEmpty()
            )
        }

        // 3. Recién reproducidas / Historial (OfficialPlaylistFragment - recently)
        item(key = "smart_recently_played") {
            SmartPlaylistRow(
                title = SmartPlaylistType.RECENTLY_PLAYED.title,
                subtitle = "${recentlyPlayedSongs.size} canciones",
                icon = Icons.Default.History,
                iconTint = LarkBlueAccent,
                coverUri = recentlyPlayedSongs.firstOrNull()?.albumArtUri,
                onClick = { onSmartPlaylistClick(SmartPlaylistType.RECENTLY_PLAYED) },
                onPlay = { onPlaySmartPlaylist(recentlyPlayedSongs) },
                canPlay = recentlyPlayedSongs.isNotEmpty()
            )
        }

        // 4. Canciones con letras (LyricsPlaylistFragment)
        item(key = "smart_with_lyrics") {
            SmartPlaylistRow(
                title = SmartPlaylistType.WITH_LYRICS.title,
                subtitle = "${songsWithLyrics.size} canciones",
                icon = Icons.Default.Lyrics,
                iconTint = Color(0xFF25D366),
                coverUri = songsWithLyrics.firstOrNull()?.albumArtUri,
                onClick = { onSmartPlaylistClick(SmartPlaylistType.WITH_LYRICS) },
                onPlay = { onPlaySmartPlaylist(songsWithLyrics) },
                canPlay = songsWithLyrics.isNotEmpty()
            )
        }

        item(key = "user_playlists_divider") {
            HorizontalDivider(
                color = LarkSurfaceDark,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // Botón "+ Nueva lista de reproducción" (AddPlaylistHolder)
        item(key = "create_playlist_row") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCreatePlaylistClick)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    color = LarkSurfaceDark
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = LarkBlueAccent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "+ Nueva lista de reproducción",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = LarkBlueAccent
                )
            }
        }

        items(
            items = playlists,
            key = { it.id }
        ) { playlist ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlaylistClick(playlist) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val cover = playlist.songs.firstOrNull()?.albumArtUri
                if (cover != null) {
                    SongArtwork(
                        albumArtUri = cover,
                        modifier = Modifier.size(48.dp)
                    )
                } else {
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        color = LarkSurfaceDark
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                contentDescription = null,
                                tint = LarkBlueAccent,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${playlist.songs.size} canciones",
                        style = MaterialTheme.typography.bodySmall,
                        color = LarkTextSecondary
                    )
                }

                if (playlist.songs.isNotEmpty()) {
                    IconButton(onClick = { onPlayPlaylist(playlist) }) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Reproducir playlist",
                            tint = LarkBlueAccent
                        )
                    }
                }

                IconButton(onClick = { onDeletePlaylist(playlist.id) }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar playlist",
                        tint = LarkTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SmartPlaylistRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    coverUri: String?,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    canPlay: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp)),
            color = LarkSurfaceDark
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (!coverUri.isNullOrBlank()) {
                    AsyncImage(
                        model = coverUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f))
                    )
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = LarkTextSecondary
            )
        }

        if (canPlay) {
            IconButton(onClick = onPlay) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Reproducir $title",
                    tint = LarkBlueAccent
                )
            }
        }
    }
}

@Composable
private fun GroupSongsDetailView(
    title: String,
    subtitle: String,
    songs: List<Song>,
    favoriteIds: Set<Long>,
    currentSong: Song?,
    isPlaying: Boolean,
    songItemSize: SongItemSize = SongItemSize.LARGE,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    bottomContentPadding: Dp = 0.dp,
    onSongClick: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onOpenSongMenu: (Song) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(LarkSurfaceDark)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = LarkTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (songs.isNotEmpty()) {
                Button(
                    onClick = onPlayAll,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LarkBlueAccent,
                        contentColor = Color(0xFF06131C)
                    ),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reproducir", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (songs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay canciones en esta lista",
                    color = LarkTextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = bottomContentPadding + 24.dp)
            ) {
                items(
                    items = songs,
                    key = { it.id }
                ) { song ->
                    val isFavorite = favoriteIds.contains(song.id)
                    val isCurrentSong = currentSong?.id == song.id
                    SongRowItem(
                        song = song,
                        isFavorite = isFavorite,
                        isCurrentSong = isCurrentSong,
                        isPlaying = isPlaying && isCurrentSong,
                        songItemSize = songItemSize,
                        onClick = { onSongClick(song) },
                        onToggleFavorite = { onToggleFavorite(song.id) },
                        onLongPress = { onOpenSongMenu(song) }
                    )
                }
            }
        }
    }
}

private const val SONG_ROW_LONG_PRESS_DURATION_MS = 1000L

private enum class SongRowGestureResult {
    SHORT_TAP,
    CANCELLED
}

@Composable
fun SongRowItem(
    song: Song,
    isFavorite: Boolean,
    isCurrentSong: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onLongPress: () -> Unit = {},
    songItemSize: SongItemSize = SongItemSize.LARGE,
    modifier: Modifier = Modifier
) {
    val isLarge = songItemSize == SongItemSize.LARGE
    val rowVerticalPadding = if (isLarge) 10.dp else 8.dp
    val artworkSize = if (isLarge) 60.dp else 48.dp
    val artworkCornerRadius = if (isLarge) 12.dp else 8.dp
    val artworkIconSize = if (isLarge) 28.dp else 24.dp
    val eqBarSize = if (isLarge) 22.dp else 18.dp
    val contentSpacing = if (isLarge) 14.dp else 12.dp
    val titleStyle = if (isLarge) {
        MaterialTheme.typography.bodyLarge.copy(fontSize = 16.5.sp)
    } else {
        MaterialTheme.typography.bodyLarge
    }
    val titleWeight = when {
        isCurrentSong -> FontWeight.Bold
        isLarge -> FontWeight.SemiBold
        else -> FontWeight.Normal
    }
    val subtitleStyle = if (isLarge) {
        MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp)
    } else {
        MaterialTheme.typography.bodySmall
    }
    val interactionSource = remember { MutableInteractionSource() }
    val hapticFeedback = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    var activePress by remember { mutableStateOf<PressInteraction.Press?>(null) }

    DisposableEffect(interactionSource) {
        onDispose {
            activePress?.let { press ->
                coroutineScope.launch {
                    interactionSource.emit(PressInteraction.Cancel(press))
                }
                activePress = null
            }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .indication(interactionSource, LocalIndication.current)
            .semantics {
                onClick("Reproducir canción") {
                    currentOnClick()
                    true
                }
                onLongClick("Opciones de canción") {
                    currentOnLongPress()
                    true
                }
            }
            .pointerInput(interactionSource) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = true)
                    down.consume()

                    val touchSlop = viewConfiguration.touchSlop
                    val press = PressInteraction.Press(down.position)
                    activePress = press
                    coroutineScope.launch {
                        interactionSource.emit(press)
                    }

                    var pressSettled = false
                    try {
                        val gestureResult = withTimeoutOrNull(SONG_ROW_LONG_PRESS_DURATION_MS) {
                            var result = SongRowGestureResult.CANCELLED
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Main)

                                if (event.changes.count { it.pressed } > 1) {
                                    result = SongRowGestureResult.CANCELLED
                                    break
                                }

                                val pointerChange = event.changes.firstOrNull { it.id == down.id }
                                    ?: event.changes.firstOrNull()

                                if (pointerChange == null) {
                                    result = SongRowGestureResult.CANCELLED
                                    break
                                }

                                if (!pointerChange.pressed) {
                                    if (pointerChange.isConsumed) {
                                        result = SongRowGestureResult.CANCELLED
                                    } else {
                                        pointerChange.consume()
                                        result = SongRowGestureResult.SHORT_TAP
                                    }
                                    break
                                }

                                val distance = (pointerChange.position - down.position).getDistance()
                                if (pointerChange.isConsumed || distance > touchSlop) {
                                    result = SongRowGestureResult.CANCELLED
                                    break
                                }
                            }
                            result
                        }

                        when (gestureResult) {
                            SongRowGestureResult.SHORT_TAP -> {
                                pressSettled = true
                                activePress = null
                                coroutineScope.launch {
                                    interactionSource.emit(PressInteraction.Release(press))
                                }
                                currentOnClick()
                            }

                            SongRowGestureResult.CANCELLED -> {
                                pressSettled = true
                                activePress = null
                                coroutineScope.launch {
                                    interactionSource.emit(PressInteraction.Cancel(press))
                                }
                            }

                            null -> {
                                // Se cumplió 1 segundo exacto (1000 ms) sin mover ni soltar
                                pressSettled = true
                                activePress = null
                                coroutineScope.launch {
                                    interactionSource.emit(PressInteraction.Release(press))
                                }
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                currentOnLongPress()

                                // Consumir eventos restantes hasta levantar el dedo para no disparar onClick
                                while (true) {
                                    val remaining = awaitPointerEvent(PointerEventPass.Main)
                                    remaining.changes.forEach { it.consume() }
                                    if (remaining.changes.none { it.pressed }) {
                                        break
                                    }
                                }
                            }
                        }
                    } finally {
                        if (!pressSettled) {
                            activePress = null
                            coroutineScope.launch {
                                interactionSource.emit(PressInteraction.Cancel(press))
                            }
                        }
                    }
                }
            }
            .padding(start = 16.dp, end = 8.dp, top = rowVerticalPadding, bottom = rowVerticalPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SongArtwork(
            albumArtUri = song.albumArtUri,
            showEqualizerOverlay = isCurrentSong,
            isPlaying = isPlaying,
            cornerRadius = artworkCornerRadius,
            placeholderIconSize = artworkIconSize,
            equalizerBarSize = eqBarSize,
            thumbnailSize = artworkSize,
            modifier = Modifier.size(artworkSize)
        )

        Spacer(modifier = Modifier.width(contentSpacing))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = titleStyle,
                fontWeight = titleWeight,
                color = if (isCurrentSong) LarkBlueAccent else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (song.hasLyrics) {
                    Box(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .border(
                                width = 1.dp,
                                color = LarkBlueAccent,
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "LETRAS",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = LarkBlueAccent,
                            lineHeight = 10.sp
                        )
                    }
                }

                Text(
                    text = "${song.artist} • ${song.album}",
                    style = subtitleStyle,
                    color = LarkTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (isFavorite) "Quitar de favoritos" else "Agregar a favoritos",
                tint = if (isFavorite) MaterialTheme.colorScheme.error else LarkTextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SongArtwork(
    albumArtUri: String?,
    modifier: Modifier = Modifier,
    showEqualizerOverlay: Boolean = false,
    isPlaying: Boolean = false,
    cornerRadius: Dp = 8.dp,
    placeholderIconSize: Dp = 24.dp,
    equalizerBarSize: Dp = 18.dp,
    equalizerBarColor: Color = LarkBlueAccent,
    thumbnailSize: Dp = 60.dp
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val thumbnailPx = remember(density, thumbnailSize) {
        with(density) { thumbnailSize.roundToPx() }.coerceAtLeast(64)
    }
    val imageRequest = remember(context, albumArtUri, thumbnailPx) {
        if (albumArtUri.isNullOrBlank()) {
            null
        } else {
            ImageRequest.Builder(context)
                .data(albumArtUri)
                .size(thumbnailPx, thumbnailPx)
                .precision(Precision.INEXACT)
                .memoryCacheKey(listArtworkMemoryCacheKey(albumArtUri, thumbnailPx))
                .build()
        }
    }

    Surface(
        modifier = modifier.clip(RoundedCornerShape(cornerRadius)),
        color = LarkSurfaceDark
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.Album,
                contentDescription = null,
                tint = LarkTextSecondary.copy(alpha = 0.45f),
                modifier = Modifier.size(placeholderIconSize)
            )
            if (imageRequest != null) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = "Carátula del álbum",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (showEqualizerOverlay) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center
                ) {
                    EqualizerBarsOverlay(
                        isPlaying = isPlaying,
                        size = equalizerBarSize,
                        barColor = equalizerBarColor
                    )
                }
            }
        }
    }
}

@Composable
private fun EqualizerBarsOverlay(
    isPlaying: Boolean,
    size: Dp = 18.dp,
    barColor: Color = LarkBlueAccent
) {
    val transition = rememberInfiniteTransition(label = "eq_bars")
    val bar1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar3"
    )

    val heights = if (isPlaying) listOf(bar1, bar2, bar3) else listOf(0.4f, 0.7f, 0.35f)

    Row(
        modifier = Modifier
            .width(size)
            .height(size),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        heights.forEach { fraction ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(fraction.coerceIn(0.2f, 1f))
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
internal fun SongInfoDialog(
    song: Song,
    playCount: Int = 0,
    onEditMetadata: () -> Unit = {},
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LarkSurfaceElevated,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Información de la canción",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onEditMetadata) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar etiquetas",
                        tint = LarkBlueAccent
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InfoRow(label = "Título", value = song.title)
                InfoRow(label = "Artista", value = song.artist)
                InfoRow(label = "Álbum", value = song.album)
                InfoRow(label = "Duración", value = song.formattedDuration)
                InfoRow(label = "Tamaño", value = song.formattedFileSize)
                InfoRow(label = "Reproducciones", value = "$playCount veces")
                InfoRow(label = "Carpeta", value = song.folderName)
                InfoRow(
                    label = "Letras (.lrc)",
                    value = if (song.hasLyrics) "Disponibles" else "No detectadas"
                )
                InfoRow(
                    label = "Ruta de archivo",
                    value = song.filePath.ifEmpty { song.contentUri }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onEditMetadata,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LarkBlueAccent,
                    contentColor = Color(0xFF06131C)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Editar etiquetas", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = LarkBlueAccent)
            }
        }
    )
}

@Composable
internal fun MediaInfoEditDialog(
    song: Song,
    originalSong: Song,
    hasCustomOverride: Boolean,
    onSave: (String, String, String) -> Unit,
    onResetOriginal: () -> Unit,
    onDismiss: () -> Unit
) {
    var titleText by rememberSaveable(song.id) { mutableStateOf(song.title) }
    var artistText by rememberSaveable(song.id) { mutableStateOf(song.artist) }
    var albumText by rememberSaveable(song.id) { mutableStateOf(song.album) }

    val canSave = titleText.isNotBlank() && artistText.isNotBlank() && albumText.isNotBlank()
    val differsFromOriginal = hasCustomOverride ||
        titleText.trim() != originalSong.title ||
        artistText.trim() != originalSong.artist ||
        albumText.trim() != originalSong.album

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LarkSurfaceElevated,
        title = {
            Text(
                text = "Editar información de canción",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cabecera con carátula y ruta (inspirado en MediaInfoEditFragment: R.id.cover + R.id.tv_file_path)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LarkSurfaceDark)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SongArtwork(
                        albumArtUri = song.albumArtUri,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ruta del archivo",
                            style = MaterialTheme.typography.labelSmall,
                            color = LarkBlueAccent
                        )
                        Text(
                            text = song.filePath.ifEmpty { song.contentUri },
                            style = MaterialTheme.typography.bodySmall,
                            color = LarkTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text("Título de la canción") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = artistText,
                    onValueChange = { artistText = it },
                    label = { Text("Artista") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = albumText,
                    onValueChange = { albumText = it },
                    label = { Text("Álbum") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (differsFromOriginal) {
                    TextButton(
                        onClick = {
                            titleText = originalSong.title
                            artistText = originalSong.artist
                            albumText = originalSong.album
                            if (hasCustomOverride) {
                                onResetOriginal()
                            }
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restore,
                            contentDescription = null,
                            tint = LarkBlueAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Restaurar originales", color = LarkBlueAccent)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(titleText.trim(), artistText.trim(), albumText.trim())
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LarkBlueAccent,
                    contentColor = Color(0xFF06131C)
                )
            ) {
                Text("Guardar cambios", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = LarkTextSecondary)
            }
        }
    )
}

@Composable
private fun SettingsDialog(
    currentSongItemSize: SongItemSize,
    onSelectSongItemSize: (SongItemSize) -> Unit,
    currentVisualizerStyle: VisualizerStyle,
    onSelectVisualizerStyle: (VisualizerStyle) -> Unit,
    hiddenSongs: List<Song>,
    totalSongsCount: Int,
    onUnhideSong: (Long) -> Unit,
    onRestoreAll: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LarkSurfaceElevated,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = LarkBlueAccent
                )
                Text(
                    text = "Configuración",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sección 1: Tamaño de canciones en la lista
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ViewAgenda,
                        contentDescription = null,
                        tint = LarkBlueAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Tamaño de canciones en la lista",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SongItemSize.entries.forEach { sizeOption ->
                        val isSelected = currentSongItemSize == sizeOption
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) LarkBlueAccent.copy(alpha = 0.16f)
                                    else LarkSurfaceDark
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.dp,
                                    color = if (isSelected) LarkBlueAccent else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectSongItemSize(sizeOption) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sizeOption.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) LarkBlueAccent else Color.White
                                )
                                Text(
                                    text = sizeOption.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LarkTextSecondary
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Seleccionado",
                                    tint = LarkBlueAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                // Sección 2: Efecto Visualizador del Reproductor
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = LarkBlueAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Efecto Visualizador del Reproductor",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VisualizerStyle.entries.forEach { style ->
                        val isSelected = currentVisualizerStyle == style
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) LarkBlueAccent.copy(alpha = 0.16f)
                                    else LarkSurfaceDark
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.dp,
                                    color = if (isSelected) LarkBlueAccent else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectVisualizerStyle(style) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) LarkBlueAccent else Color.White
                                )
                                Text(
                                    text = style.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LarkTextSecondary
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Seleccionado",
                                    tint = LarkBlueAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                // Sección 3: Canciones Ocultas
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = LarkBlueAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Canciones Ocultas (${hiddenSongs.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Text(
                    text = "Total escaneado en dispositivo: $totalSongsCount pistas",
                    style = MaterialTheme.typography.labelMedium,
                    color = LarkTextSecondary
                )

                if (hiddenSongs.isEmpty()) {
                    Text(
                        text = "No tienes canciones ocultas actualmente. Puedes ocultar cualquier pista manteniendo presionada su fila durante 1 segundo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LarkTextSecondary
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        hiddenSongs.forEach { hiddenSong ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(LarkSurfaceDark)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = hiddenSong.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = hiddenSong.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LarkTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onUnhideSong(hiddenSong.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Restore,
                                        contentDescription = "Restaurar canción",
                                        tint = LarkBlueAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (hiddenSongs.isNotEmpty()) {
                Button(
                    onClick = {
                        onRestoreAll()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LarkBlueAccent,
                        contentColor = Color(0xFF06131C)
                    )
                ) {
                    Text("Restaurar todas", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = LarkBlueAccent)
            }
        }
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = LarkTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
    }
}

@Composable
private fun PermissionRequiredState(
    onRequestPermission: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.FolderOpen,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = LarkBlueAccent
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Permiso de audio requerido",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Melody necesita acceso a tus archivos de audio locales para mostrar y reproducir tu biblioteca musical.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = LarkTextSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onRequestPermission,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LarkBlueAccent,
                    contentColor = Color(0xFF06131C)
                )
            ) {
                Text("Conceder permiso", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EmptyLibraryState(
    isSearching: Boolean,
    onRefresh: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = LarkTextSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isSearching) "Sin coincidencias" else "No se encontraron canciones",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isSearching) {
                    "Intenta con otro término de búsqueda."
                } else {
                    "Agrega archivos de música a tu dispositivo y pulsa actualizar."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = LarkTextSecondary,
                textAlign = TextAlign.Center
            )
            if (!isSearching) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onRefresh,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LarkBlueAccent,
                        contentColor = Color(0xFF06131C)
                    )
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Volver a escanear", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun AddToPlaylistDialog(
    song: Song,
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (Long) -> Unit,
    onCreateNewPlaylist: (String) -> Unit
) {
    var newPlaylistName by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LarkSurfaceElevated,
        title = {
            Text(
                text = "Agregar a lista",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = LarkBlueAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newPlaylistName,
                        onValueChange = { newPlaylistName = it },
                        placeholder = { Text("Nueva lista...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (newPlaylistName.isNotBlank()) {
                                onCreateNewPlaylist(newPlaylistName.trim())
                            }
                        },
                        enabled = newPlaylistName.isNotBlank()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Crear y agregar",
                            tint = LarkBlueAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (playlists.isEmpty()) {
                    Text(
                        text = "Aún no tienes listas guardadas. Escribe un nombre arriba para crear la primera.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LarkTextSecondary
                    )
                } else {
                    Text(
                        text = "Seleccionar lista existente:",
                        style = MaterialTheme.typography.labelMedium,
                        color = LarkTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    ) {
                        items(
                            items = playlists,
                            key = { it.id }
                        ) { playlist ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectPlaylist(playlist.id) }
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                    contentDescription = null,
                                    tint = LarkBlueAccent
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = playlist.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${playlist.songs.size} canciones",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LarkTextSecondary
                                    )
                                }
                            }
                            HorizontalDivider(color = LarkSurfaceDark)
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
