package io.github.davibrasil05.playai.data.local

import io.github.davibrasil05.playai.model.LibraryEntry

fun LibraryEntryEntity.toLibraryEntry(): LibraryEntry = LibraryEntry(
    gameId = gameId,
    name = name,
    coverImageUrl = coverImageUrl,
    genres = genres,
    status = status,
    userRating = userRating,
    updatedAt = updatedAt,
)
