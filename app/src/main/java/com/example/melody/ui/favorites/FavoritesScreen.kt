package com.example.melody.ui.favorites

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.melody.domain.model.Song
import com.example.melody.ui.library.AddToPlaylistDialog
import com.example.melody.ui.library.MediaInfoEditDialog
import com.example.melody.ui.library.SongActionsBottomSheet
import com.example.melody.ui.library.SongInfoDialog
import com.example.melody.ui.library.SongRowItem
import com.example.melody.ui.library.shareSongAudio
import com.example.melody.ui.theme.LarkBackgroundDark
import com.example.melody.ui.theme.LarkBlueAccent
import com.example.melody.ui.theme.LarkTextSecondary
import com.example.melody.ui.viewmodel.PlayerUiState

@Composable
fun FavoritesScreen(
    uiState: PlayerUiState,
    onSongClick: (Song, List<Song>) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddSongToPlaylist: (Long, Long) -> Unit = { _, _ -> },
    onPlayNext: (Song) -> Unit = {},
    onCreatePlaylistAndAddSong: (String, Long) -> Unit = { _, _ -> },
    onHideSong: (Long) -> Unit = {},
    onSaveSongMetadata: (Long, String, String, String) -> Unit = { _, _, _, _ -> },
    onResetSongMetadata: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var songTargetForBottomSheet by remember { mutableStateOf<Song?>(null) }
    var songTargetForPlaylist by remember { mutableStateOf<Song?>(null) }
    var songTargetForInfo by remember { mutableStateOf<Song?>(null) }
    var songTargetForEdit by remember { mutableStateOf<Song?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LarkBackgroundDark)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Favoritos",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${uiState.favoriteSongs.size} canciones favoritas",
                    style = MaterialTheme.typography.bodySmall,
                    color = LarkTextSecondary
                )
            }

            if (uiState.favoriteSongs.isNotEmpty()) {
                Button(
                    onClick = {
                        onSongClick(uiState.favoriteSongs.first(), uiState.favoriteSongs)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LarkBlueAccent,
                        contentColor = Color(0xFF06131C)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reproducir todo", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.favoriteSongs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.HeartBroken,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = LarkTextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Aún no tienes favoritos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Marca canciones con el corazón en la biblioteca para acceder rápido a ellas aquí.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LarkTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(
                    items = uiState.favoriteSongs,
                    key = { it.id }
                ) { song ->
                    val isCurrentSong = uiState.currentSong?.id == song.id
                    SongRowItem(
                        song = song,
                        isFavorite = true,
                        isCurrentSong = isCurrentSong,
                        isPlaying = uiState.isPlaying && isCurrentSong,
                        songItemSize = uiState.songItemSize,
                        onClick = { onSongClick(song, uiState.favoriteSongs) },
                        onToggleFavorite = { onToggleFavorite(song.id) },
                        onLongPress = { songTargetForBottomSheet = song }
                    )
                }
            }
        }
    }

    songTargetForBottomSheet?.let { song ->
        val isFav = uiState.favoriteSongIds.contains(song.id)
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
}
