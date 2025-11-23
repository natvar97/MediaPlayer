package com.indialone.mediaplayer.medialist.viewmodels

import android.content.ContentResolver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.indialone.mediaplayer.medialist.models.OfflineMediaItem
import com.indialone.mediaplayer.medialist.repository.MediaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MediaLibraryViewModel @Inject constructor(
    private val repository: MediaRepository
) : ViewModel() {

    var isFromPlaylist = false
    var currentMediaItem: OfflineMediaItem? = null
    var isVideo: Boolean = false
    var currentPositionOfMedia: Int = -1
    var playlistMediaItems = listOf<OfflineMediaItem>()

    fun getCurrentOfflineMediaItem(isAudio: Boolean, position: Int): OfflineMediaItem? {
        return if (isFromPlaylist) {
            playlistMediaItems.getOrNull(position)
        } else {
            if (isAudio) {
                audioList.value.getOrNull(position)
            } else {
                videoList.value.getOrNull(position)
            }
        }
    }

    fun onNextItemClicked(isAudio: Boolean): OfflineMediaItem? {
        if (isFromPlaylist) {
            if (currentPositionOfMedia != (playlistMediaItems.size - 1)) currentPositionOfMedia++
            currentMediaItem = playlistMediaItems.getOrNull(currentPositionOfMedia)
        } else {
            if (isAudio) {
                if (currentPositionOfMedia != (audioList.value.size - 1)) currentPositionOfMedia++
                currentMediaItem = audioList.value.getOrNull(currentPositionOfMedia)
            } else {
                if (currentPositionOfMedia != (videoList.value.size - 1)) currentPositionOfMedia++
                currentMediaItem = videoList.value.getOrNull(currentPositionOfMedia)
            }
        }
        return currentMediaItem
    }

    fun onPreviousItemClicked(isAudio: Boolean): OfflineMediaItem? {
        if (currentPositionOfMedia != 0) currentPositionOfMedia--
        currentMediaItem = if (isFromPlaylist) {
            playlistMediaItems.getOrNull(currentPositionOfMedia)
        } else {
            if (isAudio) {
                audioList.value.getOrNull(currentPositionOfMedia)
            } else {
                videoList.value.getOrNull(currentPositionOfMedia)
            }
        }
        return currentMediaItem
    }

    fun isLastItem() = if (isFromPlaylist)
            currentPositionOfMedia == playlistMediaItems.size - 1
        else {
            if (isVideo) currentPositionOfMedia == videoList.value.size - 1
            else currentPositionOfMedia == audioList.value.size - 1
        }

    fun isFirstItem() = currentPositionOfMedia == 0

    private val _audioList = MutableStateFlow<List<OfflineMediaItem>>(emptyList())
    val audioList: StateFlow<List<OfflineMediaItem>> = _audioList

    private val _videoList = MutableStateFlow<List<OfflineMediaItem>>(emptyList())
    val videoList: StateFlow<List<OfflineMediaItem>> = _videoList

    fun fetchAllMediaItemsFromLocal(contentResolver: ContentResolver, isVideo: Boolean = false) {
        viewModelScope.launch {
            repository.loadAllFilesToDatabase(contentResolver, isVideo).collectLatest {
                if (isVideo) {
                    _videoList.value = it
                } else {
                    _audioList.value = it
                }
            }
        }
    }


}