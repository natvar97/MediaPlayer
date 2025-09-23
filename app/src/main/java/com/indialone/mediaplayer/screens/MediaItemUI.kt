package com.indialone.mediaplayer.screens

import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.Size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import coil.compose.AsyncImage
import com.indialone.mediaplayer.models.common.OfflineMediaItem
import com.indialone.mediaplayer.utils.toByteArray
import com.indialone.mediaplayer.utils.toFormatedTimeString
import com.indialone.mediaplayer.utils.toFormattedSizeString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

@Composable
fun MediaItemUI(mediaItem: OfflineMediaItem, onClick: () -> Unit) {
    var audioThumbnail by remember { mutableStateOf<ByteArray?>(null) }
    var duration by remember { mutableStateOf<Long?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current

    LaunchedEffect(mediaItem.contentUri) {
        isLoading = true
        val pair = withContext(Dispatchers.IO) {
            val contentUri = mediaItem.contentUri ?: Uri.EMPTY
            if (contentUri == Uri.EMPTY) {
                return@withContext null
            }

            var retriever: MediaMetadataRetriever? = null
            try {
                retriever = MediaMetadataRetriever()
                retriever.setDataSource(context, contentUri)
                val mediaDuration = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0L

                val thumbnail = if (mediaItem.isAudioFile) {
                    retriever.embeddedPicture
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        try {
                            val bitmap = context.contentResolver.loadThumbnail(
                                contentUri, Size(320, 320), null
                            )
                            bitmap.toByteArray()
                        } catch (e: IOException) {
                            e.printStackTrace()
                            retriever.getFrameAtTime(1_000_000)
                                ?.toByteArray()
                        }
                    } else {
                        retriever.embeddedPicture ?: retriever.getFrameAtTime(1_000_000)
                            ?.toByteArray()
                    }
                }
                Pair(thumbnail, mediaDuration)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            } finally {
                retriever?.release()
            }
        }
        audioThumbnail = pair?.first
        duration = pair?.second
        isLoading = false

    }

    Card(
        modifier = Modifier
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            MediaThumbnail(isLoading, audioThumbnail, mediaItem)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = mediaItem.displayName ?: "Unknown",
                        style = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
                        minLines = 3,
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Duration: ${duration?.toFormatedTimeString() ?: ""}",
                            style = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        )
                        Text(
                            text = "Size: ${mediaItem.size?.toFormattedSizeString()}",
                            style = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaThumbnail(
    isLoading: Boolean,
    audioThumbnail: ByteArray?,
    mediaItem: OfflineMediaItem
) {
    Card(
        modifier = Modifier
            .size(110.dp)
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