package com.indialone.mediaplayer.playlist.states

import com.indialone.mediaplayer.playlist.daos.PlaylistWithMediaItems

sealed class PlaylistUiState {
    object Loading : PlaylistUiState()
    data class Success(val playlists: List<PlaylistWithMediaItems?>?) : PlaylistUiState()
    data class Error(val message: String) : PlaylistUiState()
}
