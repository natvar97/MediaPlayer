package com.indialone.mediaplayer.playlist.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.indialone.mediaplayer.common.models.Screen
import com.indialone.mediaplayer.common.screens.EmptyScreen
import com.indialone.mediaplayer.medialist.utils.PlaylistItemUI
import com.indialone.mediaplayer.playlist.states.PlaylistUiState
import com.indialone.mediaplayer.playlist.viewmodels.PlaylistViewModel

@Composable
fun PlaylistScreen(
    navController: NavHostController,
    viewModel: PlaylistViewModel = hiltViewModel()
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Screen.CreatePlaylist.route)
                }
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create new playlist")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                "Playlists",
                modifier = Modifier.padding(16.dp),
                style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
            )
            val playlistUiState by viewModel.uiState.collectAsStateWithLifecycle()
            when (playlistUiState) {
                is PlaylistUiState.Loading -> {
                    Text("Loading Playlists...")
                }

                is PlaylistUiState.Success -> {
                    val playlistsList = (playlistUiState as PlaylistUiState.Success).playlists
                    if (playlistsList.isEmpty()) {
                        EmptyScreen(message = "No playlists found!")
                    } else {
                        LazyVerticalGrid (
                            contentPadding = PaddingValues(16.dp),
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = playlistsList,
                                key = { playlistWithItems -> playlistWithItems.playlist.id }
                            ) { playlistWithItems ->
                                PlaylistItemUI(
                                    playlistName = playlistWithItems.playlist.name,
                                    itemCount = playlistWithItems.mediaItems.size,
                                    onClick = { navController.navigate("playlist_details/${playlistWithItems.playlist.id}") }
                                )
                            }
                        }
                    }
                }

                is PlaylistUiState.Error -> {
                    Text("Error while loading playlists.")
                }
            }
        }
    }
}

