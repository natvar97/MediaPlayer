package com.indialone.mediaplayer.playlist.repositories

import com.indialone.mediaplayer.common.utils.toEntity
import com.indialone.mediaplayer.medialist.models.OfflineMediaItem
import com.indialone.mediaplayer.playlist.daos.PlaylistDao
import com.indialone.mediaplayer.playlist.daos.PlaylistWithMediaItems
import com.indialone.mediaplayer.playlist.entities.PlaylistEntity
import com.indialone.mediaplayer.playlist.entities.PlaylistMediaCrossRef
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepositoryImpl @Inject constructor(private val dao: PlaylistDao) : PlaylistRepository {
    override fun getPlaylists(): Flow<List<PlaylistWithMediaItems>> {
        return dao.getPlaylistsWithMediaItems()
    }

    override fun getPlaylistWithMediaItems(playlistId: Long): Flow<PlaylistWithMediaItems> {
        return dao.getPlaylistWithMediaItems(playlistId)
    }

    override suspend fun createPlaylist(
        name: String,
        mediaItems: List<OfflineMediaItem>
    ) {
        val newPlaylist = PlaylistEntity(name = name)
        val playlistId = dao.insertEntity(newPlaylist)
        val mediaEntities = mediaItems.map { it.toEntity() }
        dao.insertMediaItems(mediaEntities)
        val crossRefs = mediaEntities.map {
            PlaylistMediaCrossRef(playlistId = playlistId, mediaId = it.id)
        }
        dao.addMediaItemsToPlaylist(crossRefs)
    }

    override suspend fun renamePlaylist(id: Long, name: String) {
        dao.updatePlaylist(PlaylistEntity(id, name))
    }

    override suspend fun removeMediaItem(id: Long, mediaId: Long) {
        dao.removeMediaItemFromPlaylist(PlaylistMediaCrossRef(id, mediaId))
    }

    override suspend fun removePlaylist(id: Long) {
        dao.deleteEntity(id)
    }


}