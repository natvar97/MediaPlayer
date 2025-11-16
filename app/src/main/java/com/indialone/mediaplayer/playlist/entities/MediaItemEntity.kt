package com.indialone.mediaplayer.playlist.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.indialone.mediaplayer.common.utils.DatabaseConstants.PRIMARY_KEY_MEDIA_ID
import com.indialone.mediaplayer.common.utils.DatabaseConstants.TABLE_MEDIA_ITEMS

@Entity(TABLE_MEDIA_ITEMS)
data class MediaItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = PRIMARY_KEY_MEDIA_ID)
    var id: Long = 0,
    var path: String,
    var displayName: String,
    var dateModified: Long,
    var mimeType: String,
    var size: Long,
    var contentUri: String,
    var isAudioFile: Boolean = false
)
