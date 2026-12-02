package io.github.davibrasil05.playai.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.davibrasil05.playai.data.local.LibraryDao
import io.github.davibrasil05.playai.data.local.PlayAiDatabase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PlayAiDatabase =
        Room.databaseBuilder(context, PlayAiDatabase::class.java, "playai.db").build()

    @Provides
    fun provideLibraryDao(database: PlayAiDatabase): LibraryDao = database.libraryDao()
}
