package com.indialone.mediaplayer.medialist.enums

import android.webkit.MimeTypeMap

enum class MediaFileType(val extensions: List<String?>) {
    AUDIO(
        listOf(
            MimeTypeMap.getSingleton().getMimeTypeFromExtension("mp3"),
            MimeTypeMap.getSingleton().getMimeTypeFromExtension("wav"),
            MimeTypeMap.getSingleton().getMimeTypeFromExtension("aac"),
//            MimeTypeMap.getSingleton().getMimeTypeFromExtension("ogg"),
        )
    ),
    VIDEO(
        listOf(
            MimeTypeMap.getSingleton().getMimeTypeFromExtension("mp4"),
            MimeTypeMap.getSingleton().getMimeTypeFromExtension("mkv"),
            MimeTypeMap.getSingleton().getMimeTypeFromExtension("mov"),
            MimeTypeMap.getSingleton().getMimeTypeFromExtension("wmv"),
            MimeTypeMap.getSingleton().getMimeTypeFromExtension("webm"),
            MimeTypeMap.getSingleton().getMimeTypeFromExtension("flv"),
        )
    )
}