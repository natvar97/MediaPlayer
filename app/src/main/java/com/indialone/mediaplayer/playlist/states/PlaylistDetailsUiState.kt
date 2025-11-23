package com.indialone.mediaplayer.playlist.states

import com.indialone.mediaplayer.playlist.daos.PlaylistWithMediaItems

sealed class PlaylistDetailsUiState {
    object Loading : PlaylistDetailsUiState()
    data class Success(val playlist: PlaylistWithMediaItems?) : PlaylistDetailsUiState()
    data class Error(val message: String?) : PlaylistDetailsUiState()
}
