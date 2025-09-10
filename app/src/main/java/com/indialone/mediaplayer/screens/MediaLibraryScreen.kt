package com.indialone.mediaplayer.screens

import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.Size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.indialone.mediaplayer.models.common.OfflineMediaItem
import com.indialone.mediaplayer.models.common.Screen
import com.indialone.mediaplayer.utils.toByteArray
import com.indialone.mediaplayer.viewmodels.MediaLibraryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException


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
        VideoGrid(videoList) { position, mediaItem ->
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
        VideoGrid(audioList) { position, mediaItem ->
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
fun VideoGrid(
    mediaList: List<OfflineMediaItem>,
    onVideoClick: (Int, OfflineMediaItem) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 128.dp),
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
    ) {
        itemsIndexed(mediaList) { position,  mediaItem ->
            MediaThumbnail(
                mediaItem = mediaItem,
                onClick = { onVideoClick(position, mediaItem) }
            )
        }
    }
}

@Composable
fun MediaThumbnail(mediaItem: OfflineMediaItem, onClick: () -> Unit) {
    var audioThumbnail by remember { mutableStateOf<ByteArray?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var context = LocalContext.current
    val contentUri = mediaItem.contentUri ?: Uri.EMPTY

    LaunchedEffect(mediaItem.contentUri) {
        isLoading = true
        audioThumbnail = withContext(Dispatchers.IO) {
            val contentUri = mediaItem.contentUri ?: Uri.EMPTY
            if (contentUri == Uri.EMPTY) {
                return@withContext null
            }

            var retriever: MediaMetadataRetriever? = null
            try {
                retriever = MediaMetadataRetriever()
                retriever.setDataSource(context, contentUri)

                if (mediaItem.isAudioFile) {
                    retriever.embeddedPicture
                } else {
                    // For videos, prefer the more efficient ContentResolver.loadThumbnail on Android Q+
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        try {
                            // Note: loadThumbnail can throw IOException
                            val bitmap = context.contentResolver.loadThumbnail(
                                contentUri, Size(320, 320), null
                            )
                            bitmap.toByteArray() // A helper extension function is useful here
                        } catch (e: IOException) {
                            // Fallback to retriever if loadThumbnail fails
                            e.printStackTrace()
                            retriever.getFrameAtTime(1_000_000) // 1 second in microseconds
                                ?.toByteArray() // Convert Bitmap to ByteArray
                        }
                    } else {
                        // Fallback for older Android versions
                        retriever.embeddedPicture ?: retriever.getFrameAtTime(1_000_000)
                            ?.toByteArray()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null // Return null if any error occurs
            } finally {
                retriever?.release()
            }
        }
        isLoading = false

    }
    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else if (audioThumbnail != null) {
                // 5. Once loaded, display the image.
                AsyncImage(
                    model = audioThumbnail,
                    contentDescription = mediaItem.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // 6. Show a fallback icon if there's no thumbnail or an error occurred.
                Icon(
                    Icons.Default.AudioFile,
                    contentDescription = "No thumbnail",
                    modifier = Modifier.size(50.dp)
                )
            }
        }
    }
}