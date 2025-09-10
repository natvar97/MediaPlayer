package com.indialone.mediaplayer.models.common

import androidx.annotation.DrawableRes
import com.indialone.mediaplayer.R

sealed class Screen(val route: String, val title: String, @DrawableRes val icon: Int) {
    data object Videos : Screen("videos", "Videos", R.drawable.ic_video)
    data object Audio : Screen("audio", "Audio", R.drawable.ic_audio)
    data object Playlists : Screen("playlists", "Playlists", R.drawable.ic_playlist)
    data object MediaPlayer : Screen("mediaPlayer", "", R.drawable.ic_playlist)
}