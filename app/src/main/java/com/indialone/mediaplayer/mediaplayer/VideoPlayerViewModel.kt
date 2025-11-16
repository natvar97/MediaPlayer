package com.indialone.mediaplayer.mediaplayer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.indialone.mediaplayer.mediaplayer.playback.PlayerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VideoPlayerViewModel(
    val savedStateHandler: SavedStateHandle,
    val exoPlayer: ExoPlayer
): ViewModel() {

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState = _playerState.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            super.onEvents(player, events)
            // Update the state based on player events
            viewModelScope.launch {
                _playerState.update {
                    it.copy(
                        isPlaying = player.isPlaying,
                        hasNext = player.hasNextMediaItem(),
                        hasPrevious = player.hasPreviousMediaItem(),
                        repeatMode = player.repeatMode,
                        isShuffleEnabled = player.shuffleModeEnabled
                    )
                }
                saveState()
            }
        }
    }

    init {
        exoPlayer.addListener(playerListener)
    }

    fun prepareAndPlay(mediaItems: List<MediaItem>, currentPositionOfMedia: Int) {
        exoPlayer.setMediaItems(mediaItems)
        // Restore state from SavedStateHandle
        val savedWindow = savedStateHandler.get<Int>(KEY_CURRENT_WINDOW) ?: currentPositionOfMedia
        val savedPosition = savedStateHandler.get<Long>(KEY_CURRENT_POSITION) ?: currentPositionOfMedia
        exoPlayer.prepare()
        exoPlayer.seekTo(savedWindow, savedPosition.toLong())
        exoPlayer.playWhenReady = true
    }

    fun onPlayPauseClick() {
        if (exoPlayer.isPlaying)
            exoPlayer.pause()
        else exoPlayer.play()
    }

    fun onNextClick() {
        if (exoPlayer.hasNextMediaItem())
            exoPlayer.seekToNextMediaItem()
    }

    fun onPreviousClick() {
        if (exoPlayer.hasPreviousMediaItem())
            exoPlayer.seekToPreviousMediaItem()
    }

    fun onShuffleClick() {
        exoPlayer.shuffleModeEnabled = !exoPlayer.shuffleModeEnabled
    }

    fun onRepeatClick() {
        val nextRepeatMode = when(exoPlayer.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ONE
            Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_OFF
            else -> Player.REPEAT_MODE_OFF
        }
        exoPlayer.repeatMode = nextRepeatMode
    }

    private fun saveState() {
        savedStateHandler[KEY_CURRENT_WINDOW] = exoPlayer.currentMediaItemIndex
        savedStateHandler[KEY_CURRENT_POSITION] = exoPlayer.currentPosition
    }

    override fun onCleared() {
        super.onCleared()
        saveState()
        exoPlayer.removeListener(playerListener)
        exoPlayer.release()
    }

    companion object {
        const val KEY_CURRENT_WINDOW = "current_window"
        const val KEY_CURRENT_POSITION = "current_position"
    }

}