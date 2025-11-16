package com.indialone.mediaplayer.mediaplayer.playback

import androidx.media3.common.Player

data class PlayerState(
    val isPlaying: Boolean = false,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false,

    @Player.RepeatMode
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val isShuffleEnabled: Boolean = false
)
