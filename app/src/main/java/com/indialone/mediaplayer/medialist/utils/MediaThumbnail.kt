package com.indialone.mediaplayer.medialist.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.indialone.mediaplayer.medialist.models.OfflineMediaItem

@Composable
fun MediaThumbnail(
    isLoading: Boolean,
    audioThumbnail: ByteArray?,
    mediaItem: OfflineMediaItem
) {
    Card(
        modifier = Modifier
            .fillMaxHeight()
            .aspectRatio(1f)
    )
    {
        Box(contentAlignment = Alignment.Center) {
            if (isLoading) {
                CircularProgressIndicator()
            } else if (audioThumbnail != null) {
                AsyncImage(
                    model = audioThumbnail,
                    contentDescription = mediaItem.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    Icons.Default.AudioFile,
                    contentDescription = "No thumbnail",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
        }
    }
}