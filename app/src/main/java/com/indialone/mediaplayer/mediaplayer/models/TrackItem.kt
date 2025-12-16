package com.indialone.mediaplayer.mediaplayer.models

import androidx.media3.common.TrackGroup

data class TrackItem(
    val groupIndex: Int,
    val trackIndex: Int,
    val language: String?,
    val label: String?,
    val isSelected: Boolean,
    val trackType: Int,
    val trackGroup: TrackGroup
)