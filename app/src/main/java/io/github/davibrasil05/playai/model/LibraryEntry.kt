package io.github.davibrasil05.playai.model

data class LibraryEntry(
    val gameId: Int,
    val name: String,
    val coverImageUrl: String?,
    val genres: List<String>,
    val status: GameStatus,
    val userRating: Int?,
    val updatedAt: Long,
)
