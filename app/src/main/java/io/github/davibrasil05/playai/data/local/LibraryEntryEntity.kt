package io.github.davibrasil05.playai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.github.davibrasil05.playai.model.GameStatus

@Entity(tableName = "library_entries")
data class LibraryEntryEntity(
    @PrimaryKey val gameId: Int,
    val name: String,
    val coverImageUrl: String?,
    val genres: List<String>,
    val status: GameStatus,
    val userRating: Int?,
    val updatedAt: Long,
)
