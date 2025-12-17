package com.indialone.mediaplayer.mediaplayer

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.indialone.mediaplayer.mediaplayer.playback.PlayerState
import kotlinx.coroutines.delay

@Composable
fun VideoPlayerControls(
    playerState: PlayerState,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onOpenAudio: () -> Unit,
    onOpenSubtitles: () -> Unit,
    modifier: Modifier = Modifier,
    player: ExoPlayer? = null
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val activeColor = MaterialTheme.colorScheme.primary
    val inActiveColor = Color.White

    // Progress tracking
    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var isUserSeeking by remember { mutableStateOf(false) }

    // Update progress
    LaunchedEffect(playerState.isPlaying, player) {
        while (playerState.isPlaying && player != null) {
            currentPosition = player.currentPosition
            duration = player.duration.coerceAtLeast(0L)
            if (!isUserSeeking && duration > 0) {
                sliderPosition = currentPosition.toFloat()
            }
            delay(100) // Update every 100ms for smooth progress
        }
    }

    Box(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.7f))
            .padding(
                horizontal = if (isLandscape) 32.dp else 16.dp,
                vertical = if (isLandscape) 8.dp else 16.dp
            )
    ) {
        Column {
            // Progress Bar (show only if duration is available)
            if (duration > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatDuration(currentPosition),
                        color = Color.White,
                        fontSize = if (isLandscape) 12.sp else 14.sp,
                        fontWeight = FontWeight.Normal
                    )

                    Slider(
                        value = sliderPosition,
                        onValueChange = {
                            isUserSeeking = true
                            sliderPosition = it
                        },
                        onValueChangeFinished = {
                            player?.seekTo(sliderPosition.toLong())
                            isUserSeeking = false
                        },
                        valueRange = 0f..duration.toFloat(),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    )

                    Text(
                        text = formatDuration(duration),
                        color = Color.White,
                        fontSize = if (isLandscape) 12.sp else 14.sp,
                        fontWeight = FontWeight.Normal
                    )
                }

                if (!isLandscape) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // Control Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Audio track button
                IconButton(onClick = onOpenAudio) {
                    Icon(
                        imageVector = Icons.Default.Audiotrack,
                        contentDescription = "Audio Track",
                        tint = inActiveColor,
                        modifier = Modifier.size(if (isLandscape) 24.dp else 28.dp)
                    )
                }
                // Shuffle Button
                IconButton(onClick = onShuffleClick) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (playerState.isShuffleEnabled) activeColor else inActiveColor,
                        modifier = Modifier.size(if (isLandscape) 24.dp else 28.dp)
                    )
                }

                // Previous Button
                IconButton(onClick = onPreviousClick, enabled = playerState.hasPrevious) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = if (playerState.hasPrevious) inActiveColor else Color.Gray,
                        modifier = Modifier.size(if (isLandscape) 32.dp else 36.dp)
                    )
                }

                // Play/Pause Button
                IconButton(onClick = onPlayPauseClick) {
                    Icon(
                        imageVector = if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                        tint = inActiveColor,
                        modifier = Modifier.size(if (isLandscape) 40.dp else 48.dp)
                    )
                }

                // Next Button
                IconButton(onClick = onNextClick, enabled = playerState.hasNext) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = if (playerState.hasNext) inActiveColor else Color.Gray,
                        modifier = Modifier.size(if (isLandscape) 32.dp else 36.dp)
                    )
                }

                // Repeat Button
                IconButton(onClick = onRepeatClick) {
                    val (icon, tint) = when (playerState.repeatMode) {
                        Player.REPEAT_MODE_ONE -> Icons.Default.RepeatOne to activeColor
                        Player.REPEAT_MODE_ALL -> Icons.Default.Repeat to activeColor
                        else -> Icons.Default.Repeat to inActiveColor
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = "Repeat",
                        tint = tint,
                        modifier = Modifier.size(if (isLandscape) 24.dp else 28.dp)
                    )
                }

                // Audio track button
                IconButton(onClick = onOpenSubtitles) {
                    Icon(
                        imageVector = Icons.Default.Subtitles,
                        contentDescription = "Subtitles",
                        tint = inActiveColor,
                        modifier = Modifier.size(if (isLandscape) 24.dp else 28.dp)
                    )
                }
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    var minutes = totalSeconds / 60
    val hours = minutes / 60
    minutes %= 60
    val seconds = totalSeconds % 60
    return if (hours != 0L) String.format("%02d:%02d:%02d", hours, minutes, seconds)
        else String.format("%02d:%02d", minutes, seconds)
}