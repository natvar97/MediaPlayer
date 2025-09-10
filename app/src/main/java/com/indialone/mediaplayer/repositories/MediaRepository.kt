package com.indialone.mediaplayer.repositories

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import android.util.Size
import androidx.core.database.getLongOrNull
import androidx.core.database.getStringOrNull
import com.indialone.mediaplayer.models.common.OfflineMediaItem
import com.indialone.mediaplayer.models.enums.MediaFileType
import com.indialone.mediaplayer.utils.toByteArray
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class MediaRepository @Inject constructor() {

    private val TAG = "MusicRepository"

    private fun getMediaFilesCursor(contentResolver: ContentResolver, isVideo: Boolean): Cursor? {
        val projections = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.DATE_MODIFIED,
            MediaStore.Files.FileColumns.MIME_TYPE,
            MediaStore.Files.FileColumns.SIZE
        )
        val sortBy = "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
        val selectionArgs =
            (if (isVideo) MediaFileType.VIDEO else MediaFileType.AUDIO).extensions.filterNotNull()
                .toTypedArray()
        val args = selectionArgs.joinToString { "?" }
        val selection = MediaStore.Files.FileColumns.MIME_TYPE + " IN (" + args + ")"
        val collection = getCollection()
        return contentResolver.query(
            collection,
            projections,
            selection,
            selectionArgs,
            sortBy
        )
    }

    private fun getCollection(): Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
    } else {
        MediaStore.Files.getContentUri("external")
    }

    fun loadAllFilesToDatabase(
        contentResolver: ContentResolver,
        isVideo: Boolean
    ): Flow<List<OfflineMediaItem>> = flow {
        val mediaList = mutableListOf<OfflineMediaItem>()
        getMediaFilesCursor(contentResolver, isVideo)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
                val pathColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)
                val displayNameColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val dateModifiedColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_MODIFIED)
                val mimeTypeColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
                do {
                    val id = cursor.getLong(idColumn)
                    val path = cursor.getStringOrNull(pathColumn) ?: continue
                    val displayName = cursor.getStringOrNull(displayNameColumn) ?: continue
                    val dateModified = cursor.getLongOrNull(dateModifiedColumn) ?: continue
                    val mimeType = cursor.getStringOrNull(mimeTypeColumn) ?: continue
                    val size = cursor.getLongOrNull(sizeColumn) ?: continue
                    val contentUri = ContentUris.appendId(
                        MediaStore.Files.getContentUri("external").buildUpon(),
                        id
                    ).build()
                    val albumParentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                    val albumUri = ContentUris.withAppendedId(albumParentUri, id)
                    Log.e(TAG, "loadAllFilesToDatabase: contentUri -> $contentUri")
                    Log.e(TAG, "loadAllFilesToDatabase: albumUri -> $albumUri")
                    val offlineMusicItem = OfflineMediaItem(
                        id,
                        path,
                        displayName.removeRange(displayName.lastIndex - 3, displayName.length),
                        dateModified,
                        mimeType,
                        size,
                        contentUri = contentUri,
                        isAudioFile = MediaFileType.AUDIO.extensions.contains(mimeType),
                        isLocalFile = true
                    )
                    mediaList.add(offlineMusicItem)
                } while (cursor.moveToNext())
            }
        }
        emit(mediaList)
    }.flowOn(Dispatchers.IO)

}