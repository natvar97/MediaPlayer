package com.indialone.mediaplayer.playlist.states

import com.indialone.mediaplayer.playlist.models.SelectableMediaItem

data class CreatePlaylistUiState(
    val playlistName: String = "",
    val allMediaItems: List<SelectableMediaItem> = emptyList(),
    val isLoading: Boolean = true,
    val canBeSaved: Boolean = false
)


