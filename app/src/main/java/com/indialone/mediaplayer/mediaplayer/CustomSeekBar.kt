package com.indialone.mediaplayer.mediaplayer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.media3.common.Player
import okhttp3.internal.concurrent.formatDuration

@Composable
fun CustomSeekBar(
    player: Player,
    currentPosition: Long, // Passed down from a state holder
    onSeek: (Long) -> Unit
) {
    val duration = player.duration.coerceAtLeast(0)

    Column {
        Slider(
            value = currentPosition.toFloat(),
            onValueChange = { /* Can be used for live preview while dragging */ },
            onValueChangeFinished = { onSeek(player.currentPosition) },
            valueRange = 0f..duration.toFloat(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = formatDuration(currentPosition))
            Text(text = formatDuration(duration))
        }
    }
}