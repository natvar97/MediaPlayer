package com.indialone.mediaplayer.medialist.models

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class OfflineMediaItem(
    var id: Long? = null,
    var path: String? = null,
    var displayName: String? = null,
    var dateModified: Long? = null,
    var mimeType: String? = null,
    var size: Long? = null,
    var contentUri: Uri? = null,
    var isAudioFile: Boolean = false,
    var audioThumbnail: ByteArray? = null,
    var isPlaying: Boolean = false,
    var isLocalFile: Boolean = false,
    var isSelected: Boolean = false
): Parcelable {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as OfflineMediaItem

        if (id != other.id) return false
        if (path != other.path) return false
        if (displayName != other.displayName) return false
        if (dateModified != other.dateModified) return false
        if (mimeType != other.mimeType) return false
        if (size != other.size) return false
        return contentUri == other.contentUri
    }

    override fun hashCode(): Int {
        var result = id?.hashCode() ?: 0
        result = 31 * result + (path?.hashCode() ?: 0)
        result = 31 * result + (displayName?.hashCode() ?: 0)
        result = 31 * result + (dateModified?.hashCode() ?: 0)
        result = 31 * result + (mimeType?.hashCode() ?: 0)
        result = 31 * result + (size?.hashCode() ?: 0)
        result = 31 * result + (contentUri?.hashCode() ?: 0)
        return result
    }
}