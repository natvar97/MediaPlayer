package com.indialone.mediaplayer.medialist.utils

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import com.indialone.mediaplayer.common.utils.buildAudioTrackLabel
import com.indialone.mediaplayer.common.utils.buildSubtitleTrackLabel
import com.indialone.mediaplayer.mediaplayer.models.TrackItem

@UnstableApi
@Composable
fun TrackSelectionDialog(
    title: String,
    tracks: List<TrackItem>,
    onDismiss: () -> Unit,
    onSelect: (TrackItem?) -> Unit // pass null to disable (for subtitles)
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                LazyColumn {
                    // Option to turn off (for subtitles)
                    item {
                        TextButton(
                            onClick = {
                                onSelect(null)
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Off", modifier = Modifier.fillMaxWidth())
                        }
                    }
                    itemsIndexed(tracks) { _, t ->
                        val format = t.trackGroup.getFormat(t.trackIndex)

                        val label = when (t.trackType) {
                            C.TRACK_TYPE_AUDIO -> buildAudioTrackLabel(format, t.trackIndex)
                            C.TRACK_TYPE_TEXT -> buildSubtitleTrackLabel(format, t.trackIndex)
                            else -> t.label ?: "Track ${t.trackIndex}"
                        }

                        Text(
                            text = label.ifEmpty { "Track ${t.trackIndex}" },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelect(t)
                                    onDismiss()
                                }
                                .padding(vertical = 8.dp),
                        )
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End).padding(top = 8.dp)) {
                    Text("Close")
                }
            }
        }
    }
}
