package com.indialone.mediaplayer.playlist.daos

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.indialone.mediaplayer.common.utils.DatabaseConstants.PRIMARY_KEY_MEDIA_ID
import com.indialone.mediaplayer.common.utils.DatabaseConstants.PRIMARY_KEY_PLAYLIST_ID
import com.indialone.mediaplayer.playlist.entities.MediaItemEntity
import com.indialone.mediaplayer.playlist.entities.PlaylistEntity
import com.indialone.mediaplayer.playlist.entities.PlaylistMediaCrossRef

data class PlaylistWithMediaItems(
    @Embedded
    val playlist: PlaylistEntity,
    @Relation(
        parentColumn = PRIMARY_KEY_PLAYLIST_ID,
        entityColumn = PRIMARY_KEY_MEDIA_ID,
        associateBy = Junction(PlaylistMediaCrossRef::class)
    )
    val mediaItems: List<MediaItemEntity>
)
