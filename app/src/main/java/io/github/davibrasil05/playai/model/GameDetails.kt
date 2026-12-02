package io.github.davibrasil05.playai.model

data class GameDetails(
    val id: Int,
    val name: String,
    val description: String,
    val coverImageUrl: String?,
    val rating: Double?,
    val releaseYear: Int?,
    val playtimeHours: Int,
    val developers: List<String>,
    val genres: List<String>,
    val platforms: List<String>,
    val screenshotUrls: List<String>,
)
