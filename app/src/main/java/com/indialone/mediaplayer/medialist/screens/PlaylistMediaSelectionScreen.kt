package com.indialone.mediaplayer.medialist.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.indialone.mediaplayer.medialist.models.OfflineMediaItem
import com.indialone.mediaplayer.medialist.utils.SelectionMediaItemUI

@Composable
fun MediaSelectionList(
    mediaList: List<OfflineMediaItem>,
    selectedMediaList: Set<OfflineMediaItem>,
    onCheckedChange: (Boolean, OfflineMediaItem) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.Companion
    ) {
        itemsIndexed(mediaList) { position, mediaItem ->
            SelectionMediaItemUI(
                mediaItem = mediaItem,
                isChecked = selectedMediaList.contains(mediaItem),
                onCheckedChange = { isChecked ->
                    onCheckedChange.invoke(isChecked, mediaItem)
                }
            )
        }
    }
}