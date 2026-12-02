package io.github.davibrasil05.playai.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {

    @Query("SELECT * FROM library_entries WHERE gameId = :gameId")
    fun observeEntry(gameId: Int): Flow<LibraryEntryEntity?>

    @Query("SELECT * FROM library_entries ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<LibraryEntryEntity>>

    @Upsert
    suspend fun upsert(entry: LibraryEntryEntity)

    @Query("DELETE FROM library_entries WHERE gameId = :gameId")
    suspend fun delete(gameId: Int)
}
