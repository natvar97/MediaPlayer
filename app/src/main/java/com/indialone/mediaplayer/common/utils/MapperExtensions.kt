package com.indialone.mediaplayer.common.utils

import androidx.core.net.toUri
import com.indialone.mediaplayer.medialist.models.OfflineMediaItem
import com.indialone.mediaplayer.playlist.entities.MediaItemEntity

fun OfflineMediaItem.toEntity(): MediaItemEntity {
    return MediaItemEntity(
        id = this.id ?: 0L,
        path = this.path.orEmpty(),
        displayName = this.displayName.orEmpty(),
        dateModified = this.dateModified ?: 0L,
        mimeType = this.mimeType.orEmpty(),
        size = this.size ?: 0L,
        contentUri = this.contentUri?.toString().orEmpty(),
        isAudioFile = this.isAudioFile
    )
}

fun MediaItemEntity.toOfflineMediaItem(): OfflineMediaItem {
    return OfflineMediaItem(
        id = this.id,
        path = this.path,
        displayName = this.displayName,
        dateModified = this.dateModified,
        mimeType = this.mimeType,
        size = this.size,
        contentUri = this.contentUri.toUri(),
        isAudioFile = this.isAudioFile,
        isLocalFile = true
    )
}
