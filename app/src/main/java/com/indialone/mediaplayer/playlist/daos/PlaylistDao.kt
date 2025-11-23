package com.indialone.mediaplayer.playlist.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.indialone.mediaplayer.playlist.entities.MediaItemEntity
import com.indialone.mediaplayer.playlist.entities.PlaylistEntity
import com.indialone.mediaplayer.playlist.entities.PlaylistMediaCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    // Playlist operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntity(playlistEntity: PlaylistEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMediaItems(items: List<MediaItemEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addMediaItemsToPlaylist(crossRefs: List<PlaylistMediaCrossRef>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMediaItem(mediaItemEntity: MediaItemEntity): Long

    @Update
    suspend fun updateEntity(playlistEntity: PlaylistEntity)

    @Transaction
    @Query("delete from playlists where playlistId = :id")
    suspend fun deleteEntity(id: Long)


    @Delete
    suspend fun removeMediaItemFromPlaylist(crossRef: PlaylistMediaCrossRef)

    // Query operations
    @Transaction
    @Query("select * from playlists")
    fun getPlaylistsWithMediaItems(): Flow<List<PlaylistWithMediaItems>>

    @Transaction
    @Query("select * from playlists where playlistId = :playlistId")
    fun getPlaylistWithMediaItems(playlistId: Long): Flow<PlaylistWithMediaItems>

    @Update
    suspend fun updatePlaylist(playlistEntity: PlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCrossRef(crossRef: PlaylistMediaCrossRef)

}