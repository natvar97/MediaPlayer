package com.indialone.mediaplayer.playlist.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.indialone.mediaplayer.common.models.Screen
import com.indialone.mediaplayer.common.screens.EmptyScreen
import com.indialone.mediaplayer.common.utils.AppConstants
import com.indialone.mediaplayer.common.utils.toOfflineMediaItem
import com.indialone.mediaplayer.medialist.screens.MediaLinearList
import com.indialone.mediaplayer.medialist.viewmodels.MediaLibraryViewModel
import com.indialone.mediaplayer.playlist.states.PlaylistDetailsUiState
import com.indialone.mediaplayer.playlist.viewmodels.PlaylistViewModel

@Composable
fun PlaylistDetailsScreen(
    navController: NavHostController,
    viewModel: MediaLibraryViewModel
) {
    val context = LocalContext.current
    val playlistViewModel: PlaylistViewModel = hiltViewModel()
    val playlistId = navController.currentBackStackEntry?.arguments?.getLong(AppConstants.ARG_PLAYLIST_ID) ?: 0L
    var playlistName by remember { mutableStateOf("Playlist Details") }

    var showDeletePlaylistDialog by remember { mutableStateOf(false) }

    LaunchedEffect(playlistId) {
        Log.e("TAG", "PlaylistDetailsScreen: LaunchedEffect method called")
        playlistViewModel.getPlaylistById(playlistId)
    }

    val playlistDetailsState by playlistViewModel.getPlaylistDetailsById.collectAsStateWithLifecycle()
    Log.e("TAG", "PlaylistDetailsScreen: playlistId -> $playlistId")
    Log.e("TAG", "PlaylistDetailsScreen: playlistDetails -> $playlistDetailsState")

    if (showDeletePlaylistDialog) {
        DeletePlaylistDialog(
            onDelete = {
                showDeletePlaylistDialog = false
                navController.popBackStack()
                playlistViewModel.deletePlaylist(playlistId)
                Toast.makeText(context, "Playlist deleted!", Toast.LENGTH_SHORT).show()
            }, onDismiss = {
                showDeletePlaylistDialog = false
            }
        )
    }

    Column(
        Modifier.fillMaxSize(), horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                playlistName,
                modifier = Modifier.padding(16.dp),
                style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
            )
            Button(
                modifier = Modifier.padding(16.dp),
                onClick = {
                    showDeletePlaylistDialog = true
                }
            ) {
                Text(
                    "Delete Playlist",
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Companion.Medium)
                )
            }
        }
        when (playlistDetailsState) {
            is PlaylistDetailsUiState.Loading -> {
                Text("Loading Playlist Details...")
            }

            is PlaylistDetailsUiState.Success -> {
                val playlistDetails =
                    (playlistDetailsState as? PlaylistDetailsUiState.Success)?.playlist
                playlistName = playlistDetails?.playlist?.name ?: "Unknown"
                val mediaList = playlistDetails?.mediaItems
                if (mediaList.isNullOrEmpty()) {
                    EmptyScreen(
                        message = "No audios found in playlist \"$playlistName\"!"
                    )
                } else {
                    val mediaOfflineItems = mediaList.map { it.toOfflineMediaItem() }
                    MediaLinearList(mediaOfflineItems) { position, mediaItem ->
                        viewModel.currentMediaItem = mediaItem
                        viewModel.isVideo = false
                        viewModel.currentPositionOfMedia = position
                        viewModel.isFromPlaylist = true
                        viewModel.playlistMediaItems = mediaOfflineItems
                        navController.navigate(Screen.MediaPlayer.route)
                    }
                }
            }

            is PlaylistDetailsUiState.Error -> {

            }
        }
    }
}