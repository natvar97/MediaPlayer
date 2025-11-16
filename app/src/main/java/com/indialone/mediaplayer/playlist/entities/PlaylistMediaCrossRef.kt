package com.indialone.mediaplayer.playlist.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.indialone.mediaplayer.common.utils.DatabaseConstants.PRIMARY_KEY_MEDIA_ID
import com.indialone.mediaplayer.common.utils.DatabaseConstants.PRIMARY_KEY_PLAYLIST_ID
import com.indialone.mediaplayer.common.utils.DatabaseConstants.TABLE_PLAYLIST_MEDIA_CROSS_REF

@Entity(tableName = TABLE_PLAYLIST_MEDIA_CROSS_REF,
    primaryKeys = [PRIMARY_KEY_PLAYLIST_ID, PRIMARY_KEY_MEDIA_ID],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = [PRIMARY_KEY_PLAYLIST_ID],
            childColumns = [PRIMARY_KEY_PLAYLIST_ID],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MediaItemEntity::class,
            parentColumns = [PRIMARY_KEY_MEDIA_ID],
            childColumns = [PRIMARY_KEY_MEDIA_ID],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = [PRIMARY_KEY_MEDIA_ID])]
)
data class PlaylistMediaCrossRef(
    val playlistId: Long = 0,
    val mediaId: Long = 0
)
