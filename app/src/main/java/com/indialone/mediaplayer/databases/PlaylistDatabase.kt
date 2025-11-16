package com.indialone.mediaplayer.databases

import androidx.room.Database
import androidx.room.RoomDatabase
import com.indialone.mediaplayer.playlist.daos.PlaylistDao
import com.indialone.mediaplayer.playlist.entities.MediaItemEntity
import com.indialone.mediaplayer.playlist.entities.PlaylistEntity
import com.indialone.mediaplayer.playlist.entities.PlaylistMediaCrossRef

@Database(
    entities = [PlaylistEntity::class, MediaItemEntity::class, PlaylistMediaCrossRef::class],
    version = 1,
    exportSchema = false
)
abstract class PlaylistDatabase: RoomDatabase() {

    abstract fun playlistDao(): PlaylistDao

/*    companion object {
        private var INSTANCE: PlaylistDatabase? = null

        fun getDatabase(context: Context) : PlaylistDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PlaylistDatabase::class.java,
                    DATABASE_NAME
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }*/
}