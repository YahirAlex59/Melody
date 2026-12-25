package com.example.melody

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.melody.ui.library.LibraryScreen
import com.example.melody.ui.player.ExpandablePlayerContainer
import com.example.melody.ui.player.miniPlayerMetricsFor
import com.example.melody.ui.theme.LarkBackgroundDark
import com.example.melody.ui.theme.MelodyTheme
import com.example.melody.ui.viewmodel.PlayerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MelodyTheme {
                MelodyApp()
            }
        }
    }
}

@Composable
fun MelodyApp(
    playerViewModel: PlayerViewModel = viewModel()
) {
    val uiState by playerViewModel.uiState.collectAsStateWithLifecycle()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val miniMetrics = miniPlayerMetricsFor(uiState.songItemSize)
    val bottomContentPadding = if (uiState.currentSong != null) {
        miniMetrics.contentHeight + navBarBottom
    } else {
        navBarBottom
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LarkBackgroundDark)
    ) {
        LibraryScreen(
            uiState = uiState,
            onPermissionResult = playerViewModel::onPermissionResult,
            onRefresh = playerViewModel::refreshLibrary,
            onSearchQueryChange = playerViewModel::updateSearchQuery,
            onSortOptionChange = { option -> playerViewModel.updateSortOption(option) },
            onToggleSortDirection = playerViewModel::toggleSortDirection,
            onGroupSortOptionChange = { option -> playerViewModel.updateGroupSortOption(option) },
            onToggleGroupSortDirection = playerViewModel::toggleGroupSortDirection,
            onSelectTab = playerViewModel::selectLibraryTab,
            onSongClick = playerViewModel::playSongFromQueue,
            onPlayNext = playerViewModel::playNext,
            onToggleFavorite = playerViewModel::toggleFavorite,
            onHideSong = playerViewModel::hideSong,
            onUnhideSong = playerViewModel::unhideSong,
            onRestoreAllHiddenSongs = playerViewModel::restoreAllHiddenSongs,
            onAddSongToPlaylist = playerViewModel::addSongToPlaylist,
            onCreatePlaylistAndAddSong = playerViewModel::createPlaylistAndAddSong,
            onCreatePlaylist = playerViewModel::createPlaylist,
            onDeletePlaylist = playerViewModel::deletePlaylist,
            onRemoveSongFromPlaylist = playerViewModel::removeSongFromPlaylist,
            onSaveSongMetadata = playerViewModel::saveSongMetadata,
            onResetSongMetadata = playerViewModel::resetSongMetadata,
            onSetVisualizerStyle = playerViewModel::setVisualizerStyle,
            onSetSongItemSize = playerViewModel::setSongItemSize,
            bottomContentPadding = bottomContentPadding,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        )

        if (uiState.currentSong != null) {
            ExpandablePlayerContainer(
                uiState = uiState,
                onTogglePlayPause = playerViewModel::togglePlayPause,
                onCyclePlaybackMode = playerViewModel::cyclePlaybackMode,
                onSetPlaybackModeRepeatOne = playerViewModel::setPlaybackModeRepeatOne,
                onSetPlaybackModeRepeatAll = playerViewModel::setPlaybackModeRepeatAll,
                onSetPlaybackModeShuffle = playerViewModel::setPlaybackModeShuffle,
                onSeekTo = playerViewModel::seekTo,
                onSkipNext = playerViewModel::skipToNext,
                onSkipPrevious = playerViewModel::skipToPrevious,
                onToggleFavorite = playerViewModel::toggleFavorite,
                onSelectQueueIndex = playerViewModel::playQueueItemAt,
                onClearQueueExceptCurrent = playerViewModel::clearQueueExceptCurrent,
                onMoveQueueItem = playerViewModel::moveQueueItem,
                onSetPlaybackSpeed = playerViewModel::setPlaybackSpeed,
                onSetSleepTimer = playerViewModel::setSleepTimer,
                onSetVisualizerStyle = playerViewModel::setVisualizerStyle,
                onSetEqualizerEnabled = playerViewModel::setEqualizerEnabled,
                onSelectEqualizerPreset = playerViewModel::selectEqualizerPreset,
                onSetEqualizerBandLevel = playerViewModel::setEqualizerBandLevel,
                onSetBassBoostStrength = playerViewModel::setBassBoostStrength,
                onResetEqualizer = playerViewModel::resetEqualizer,
                onAddSongToPlaylist = playerViewModel::addSongToPlaylist,
                onCreatePlaylistAndAddSong = playerViewModel::createPlaylistAndAddSong,
                onSaveSongMetadata = playerViewModel::saveSongMetadata,
                onResetSongMetadata = playerViewModel::resetSongMetadata,
                onHideSong = playerViewModel::hideSong
            )
        }
    }
}
