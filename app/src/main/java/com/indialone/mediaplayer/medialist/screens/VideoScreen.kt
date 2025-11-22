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
fun VideoScreen(viewModel: MediaLibraryViewModel, navController: NavHostController) {
    val videoList by viewModel.videoList.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            "Videos",
            modifier = Modifier.padding(16.dp),
            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
        )
        if (videoList.isEmpty()) {
            EmptyScreen(message = "No videos found!")
        } else {
            MediaLinearList(videoList) { position, mediaItem ->
                viewModel.isFromPlaylist = false
                viewModel.currentMediaItem = mediaItem
                viewModel.isVideo = true
                viewModel.currentPositionOfMedia = position
                navController.navigate(Screen.MediaPlayer.route)
            }
        }
    }
}