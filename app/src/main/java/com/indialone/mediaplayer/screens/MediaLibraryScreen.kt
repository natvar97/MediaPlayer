package com.indialone.mediaplayer.screens

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.navigation.NavHostController
import com.indialone.mediaplayer.models.common.OfflineMediaItem
import com.indialone.mediaplayer.models.common.Screen
import com.indialone.mediaplayer.viewmodels.MediaLibraryViewModel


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
        VideoLinearList(videoList) { position, mediaItem ->
            viewModel.currentMediaItem = mediaItem
            viewModel.isVideo = true
            viewModel.currentPositionOfMedia = position
            navController.navigate(Screen.MediaPlayer.route)
        }
    }
}

@Composable
fun rememberExoPlayer(uri: Uri): ExoPlayer {
    val context = LocalContext.current

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare() // Prepares the player to play the media
            playWhenReady = true // Starts playback as soon as the media is ready
        }
    }

    // Release the player when the composable is disposed
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    return exoPlayer
}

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
        VideoLinearList(audioList) { position, mediaItem ->
            viewModel.currentMediaItem = mediaItem
            viewModel.isVideo = false
            viewModel.currentPositionOfMedia = position
            navController.navigate(Screen.MediaPlayer.route)
        }
    }
}

@Composable
fun PlaylistScreen(viewModel: MediaLibraryViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            "Playlists",
            modifier = Modifier.padding(16.dp),
            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Playlists will be shown here.")
        }
    }
}

@Composable
fun VideoLinearList(
    mediaList: List<OfflineMediaItem>,
    onVideoClick: (Int, OfflineMediaItem) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
    ) {
        itemsIndexed(mediaList) { position,  mediaItem ->
            MediaItemUI(
                mediaItem = mediaItem,
                onClick = { onVideoClick(position, mediaItem) }
            )
        }
    }
}

