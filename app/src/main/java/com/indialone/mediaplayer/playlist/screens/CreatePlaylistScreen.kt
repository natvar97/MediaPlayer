package com.indialone.mediaplayer.playlist.screens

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
import androidx.compose.runtime.collectAsState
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
import androidx.navigation.NavHostController
import com.indialone.mediaplayer.common.screens.EmptyScreen
import com.indialone.mediaplayer.medialist.screens.MediaSelectionList
import com.indialone.mediaplayer.medialist.utils.CreatePlaylistDialog
import com.indialone.mediaplayer.medialist.viewmodels.MediaLibraryViewModel
import com.indialone.mediaplayer.playlist.viewmodels.PlaylistViewModel

@Composable
fun CreatePlaylistScreen(
    navController: NavHostController,
    viewModel: MediaLibraryViewModel
) {
    val context = LocalContext.current
    val audioList by viewModel.audioList.collectAsState()
    val playlistViewModel: PlaylistViewModel = hiltViewModel()
    val selectedItems by playlistViewModel.selectedItems.collectAsState()
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onCreate = { playlistName ->
                playlistViewModel.createPlaylist(playlistName, selectedItems.toList())
                showCreatePlaylistDialog = false
                Toast.makeText(context, "Playlist created!", Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            }, onDismiss = {
                showCreatePlaylistDialog = false
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.Companion.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Create New Playlist",
                modifier = Modifier.padding(16.dp),
                style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Companion.Bold)
            )
            Button(
                modifier = Modifier.padding(16.dp),
                onClick = {
                    if (selectedItems.isEmpty())
                        Toast.makeText(
                            context,
                            "Please select at least one item to create a playlist!",
                            Toast.LENGTH_SHORT
                        ).show()
                    else
                        showCreatePlaylistDialog = true
                }
            ) {
                Text(
                    "Create",
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Companion.Medium)
                )
            }
        }
        if (audioList.isEmpty()) {
            EmptyScreen(message = "No audios found!")
        } else {
            MediaSelectionList(audioList, selectedItems) { isChecked, mediaItem ->
                playlistViewModel.onItemChecked(isChecked, mediaItem)
            }
        }
    }
}