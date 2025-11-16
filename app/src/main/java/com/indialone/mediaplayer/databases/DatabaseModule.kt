package com.indialone.mediaplayer.databases

import android.content.Context
import androidx.room.Room
import com.indialone.mediaplayer.common.utils.DatabaseConstants.DATABASE_NAME
import com.indialone.mediaplayer.playlist.daos.PlaylistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext appContext: Context
    ): PlaylistDatabase {
        return Room.databaseBuilder(
            appContext,
            PlaylistDatabase::class.java,
            DATABASE_NAME
        ).build()
    }

    @Provides
    fun providePlaylistDao(database: PlaylistDatabase): PlaylistDao {
        return database.playlistDao()
    }
}
