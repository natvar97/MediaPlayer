package com.indialone.mediaplayer.playlist.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.indialone.mediaplayer.common.utils.DatabaseConstants.PRIMARY_KEY_PLAYLIST_ID
import com.indialone.mediaplayer.common.utils.DatabaseConstants.TABLE_PLAYLISTS

@Entity(tableName = TABLE_PLAYLISTS)
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = PRIMARY_KEY_PLAYLIST_ID)
    val id: Long = 0,
    val name: String
)