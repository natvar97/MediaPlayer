package com.indialone.mediaplayer.playlist.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.indialone.mediaplayer.medialist.models.OfflineMediaItem
import com.indialone.mediaplayer.playlist.entities.MediaItemEntity
import com.indialone.mediaplayer.playlist.repositories.PlaylistRepositoryImpl
import com.indialone.mediaplayer.playlist.states.PlaylistUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val repository: PlaylistRepositoryImpl
) : ViewModel() {

    private val _uiState: MutableStateFlow<PlaylistUiState> =
        MutableStateFlow(PlaylistUiState.Loading)
    val uiState: StateFlow<PlaylistUiState> = _uiState

    private val allMediaItemsStateFlow = repository.getPlaylistsWithMediaItems()

    init {
        viewModelScope.launch {
            repository.getPlaylistsWithMediaItems()
                .catch { e ->  _uiState.value = PlaylistUiState.Error(e.message ?: "") }
                .collect {
                    _uiState.value = PlaylistUiState.Success(it)
                }
        }
    }

    fun insertMediaEntities(mediaItems: List<MediaItemEntity>) {

    }

    fun createPlaylist(name: String, mediaItems: List<OfflineMediaItem>) {
        viewModelScope.launch {
            repository.createPlaylist(name, mediaItems)
        }
    }

    private val _selectedItems = MutableStateFlow<MutableSet<OfflineMediaItem>>(mutableSetOf())
    val selectedItems : StateFlow<Set<OfflineMediaItem>> get() = _selectedItems

    fun onItemChecked(isChecked: Boolean, mediaItem: OfflineMediaItem) {
        val current = _selectedItems.value.toMutableSet()
        if (isChecked) {
            current.add(mediaItem)
        } else {
            current.remove(mediaItem)
        }
        _selectedItems.value = current
    }

}