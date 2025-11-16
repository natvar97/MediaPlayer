package com.indialone.mediaplayer.playlist.repositories

import com.indialone.mediaplayer.medialist.models.OfflineMediaItem
import com.indialone.mediaplayer.playlist.daos.PlaylistWithMediaItems
import com.indialone.mediaplayer.playlist.entities.MediaItemEntity
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun getPlaylistsWithMediaItems(): Flow<List<PlaylistWithMediaItems>>
    fun getPlaylistWithMediaItems(playlistId: Long): Flow<PlaylistWithMediaItems>
    suspend fun createPlaylist(name: String, mediaItems: List<OfflineMediaItem>)
    suspend fun insertMediaItem(mediaItemEntity: MediaItemEntity)
}