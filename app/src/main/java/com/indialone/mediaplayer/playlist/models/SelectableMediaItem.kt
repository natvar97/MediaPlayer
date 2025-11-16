package com.indialone.mediaplayer.playlist.models

import com.indialone.mediaplayer.playlist.entities.MediaItemEntity

data class SelectableMediaItem(
    val mediaItem: MediaItemEntity,
    val isSelected: Boolean
)
