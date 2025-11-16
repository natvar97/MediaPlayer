package com.indialone.mediaplayer.playlist.models

sealed class CreatePlaylistEvent {
    data class OnNameChange(val name: String) : CreatePlaylistEvent()
    data class OnMediaItemToggle(val mediaId: Long) : CreatePlaylistEvent()
    object OnSavePlaylist : CreatePlaylistEvent()
}