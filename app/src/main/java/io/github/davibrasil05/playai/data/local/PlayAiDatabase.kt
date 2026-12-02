package io.github.davibrasil05.playai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [LibraryEntryEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class PlayAiDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao
}
