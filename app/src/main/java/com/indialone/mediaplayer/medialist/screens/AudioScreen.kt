package com.indialone.mediaplayer.medialist.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.indialone.mediaplayer.common.models.Screen
import com.indialone.mediaplayer.common.screens.EmptyScreen
import com.indialone.mediaplayer.medialist.viewmodels.MediaLibraryViewModel

@Composable
fun AudioScreen(viewModel: MediaLibraryViewModel, navController: NavHostController) {
    val audioList by viewModel.audioList.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            "Audios",
            modifier = Modifier.padding(16.dp),
            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
        )
        if (audioList.isEmpty()) {
            EmptyScreen(message = "No audios found!")
        } else {
            MediaLinearList(audioList) { position, mediaItem ->
                viewModel.isFromPlaylist = false
                viewModel.currentMediaItem = mediaItem
                viewModel.isVideo = false
                viewModel.currentPositionOfMedia = position
                navController.navigate(Screen.MediaPlayer.route)
            }
        }
    }
}