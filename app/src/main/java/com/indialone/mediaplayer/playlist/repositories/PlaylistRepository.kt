package com.indialone.mediaplayer.playlist.repositories

import com.indialone.mediaplayer.medialist.models.OfflineMediaItem
import com.indialone.mediaplayer.playlist.daos.PlaylistWithMediaItems
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun getPlaylists(): Flow<List<PlaylistWithMediaItems>>
    fun getPlaylistWithMediaItems(playlistId: Long): Flow<PlaylistWithMediaItems>
    suspend fun createPlaylist(name: String, mediaItems: List<OfflineMediaItem>)
    suspend fun renamePlaylist(id: Long, name: String)
    suspend fun removeMediaItem(id: Long, mediaId: Long)
    suspend fun removePlaylist(id: Long)
}