package com.indialone.mediaplayer.medialist.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.indialone.mediaplayer.medialist.models.OfflineMediaItem
import com.indialone.mediaplayer.medialist.utils.MediaItemUI

@Composable
fun MediaLinearList(
    mediaList: List<OfflineMediaItem>,
    onVideoClick: (Int, OfflineMediaItem) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.Companion
    ) {
        itemsIndexed(mediaList) { position, mediaItem ->
            MediaItemUI(
                mediaItem = mediaItem,
                onClick = { onVideoClick(position, mediaItem) }
            )
        }
    }
}