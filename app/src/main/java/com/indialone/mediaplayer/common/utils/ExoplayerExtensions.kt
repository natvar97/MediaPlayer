package com.indialone.mediaplayer.common.utils

import androidx.media3.common.C
import androidx.media3.common.C.TRACK_TYPE_TEXT
import androidx.media3.common.Format
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import com.indialone.mediaplayer.mediaplayer.models.TrackItem
import java.util.Locale


@UnstableApi
fun ExoPlayer.getTracks(trackType: Int): List<TrackItem> {
    val player = this
    val result = mutableListOf<TrackItem>()

    val groups = player.currentTracks.groups

    groups.forEachIndexed { groupIndex, group ->
        if (group.type == trackType) {

            val trackGroup = group.mediaTrackGroup
            for (trackIndex in 0 until group.length) {

                val format = trackGroup.getFormat(trackIndex)
                val lang = format.language
                val label = format.label ?: format.id ?: format.language

                result.add(
                    TrackItem(
                        groupIndex = groupIndex,
                        trackIndex = trackIndex,
                        language = lang,
                        label = label,
                        isSelected = group.isTrackSelected(trackIndex),
                        trackType = trackType,
                        trackGroup = trackGroup
                    )
                )
            }
        }
    }
    return result
}

@UnstableApi
fun ExoPlayer.applyTrackOverride(
    trackSelector: DefaultTrackSelector,
    item: TrackItem
) {
    val player = this
    val groups = player.currentTracks.groups
    // Ensure the group index is valid
    val group = groups.getOrNull(item.groupIndex) ?: return

    val trackGroup = group.mediaTrackGroup

    // Create the override for the specific track index
    val override = TrackSelectionOverride(
        trackGroup,
        listOf(item.trackIndex)
    )

    val params = trackSelector
        .buildUponParameters()
        .setTrackTypeDisabled(group.type, false)
        .clearOverridesOfType(group.type)
        .addOverride(override)
        .build()

    this.trackSelector?.parameters = params
}

@UnstableApi
fun ExoPlayer.disableSubtitles(trackSelector: DefaultTrackSelector) {
    this.trackSelector?.parameters = trackSelector
        .buildUponParameters()
        .clearOverridesOfType(TRACK_TYPE_TEXT)
        .setTrackTypeDisabled(TRACK_TYPE_TEXT, true)
        .build()
}

@UnstableApi
fun DefaultTrackSelector.clearAllOverrides() {
    val trackSelector = this
    trackSelector.parameters = trackSelector.buildUponParameters()
        .clearOverrides()
        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false) // re-enable text renderer
        .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
        .build()
}

fun String?.getLanguageName(): String? {
    val code = this
    if (code.isNullOrBlank()) return null
    return try {
        Locale(code).displayLanguage.takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

fun buildAudioTrackLabel(format: Format, fallbackIndex: Int): String {
    val lang = format.language.getLanguageName() ?: "Unknown"
    val mime = format.sampleMimeType?.substringAfterLast('/')?.uppercase() ?: ""
    val channels = when (format.channelCount) {
        1 -> "Mono"
        2 -> "Stereo"
        6 -> "5.1"
        8 -> "7.1"
        else -> "${format.channelCount} ch"
    }
    return lang
/*
    return listOf(lang, mime, channels)
        .filter { it.isNotBlank() }
        .joinToString(" — ")
        .ifEmpty { "Audio Track $fallbackIndex" }
*/
}

fun buildSubtitleTrackLabel(format: Format, fallbackIndex: Int): String {
    val lang = format.language.getLanguageName() ?: "Unknown"

    val type = when {
        format.sampleMimeType?.contains("srt", true) == true -> "SRT"
        format.sampleMimeType?.contains("vtt", true) == true -> "VTT"
        format.sampleMimeType?.contains("subrip", true) == true -> "SRT"
        else -> format.sampleMimeType?.substringAfterLast('/')?.uppercase() ?: ""
    }

    val result = if (type.isNotBlank()) "$lang ($type)" else lang
    return result.ifEmpty { "Subtitle $fallbackIndex" }
}
