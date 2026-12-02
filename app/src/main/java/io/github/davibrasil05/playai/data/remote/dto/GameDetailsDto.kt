package io.github.davibrasil05.playai.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GameDetailsDto(
    val id: Int,
    val name: String,
    @SerialName("description_raw") val descriptionRaw: String? = null,
    @SerialName("background_image") val backgroundImage: String? = null,
    val rating: Double = 0.0,
    val released: String? = null,
    val playtime: Int = 0,
    val developers: List<DeveloperDto>? = null,
    val genres: List<GenreDto>? = null,
    val platforms: List<PlatformWrapperDto>? = null,
)

@Serializable
data class DeveloperDto(
    val id: Int,
    val name: String,
)

@Serializable
data class ScreenshotsResponseDto(
    val results: List<ScreenshotDto>,
)

@Serializable
data class ScreenshotDto(
    val id: Int,
    val image: String,
)
