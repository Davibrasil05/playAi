package io.github.davibrasil05.playai.data.remote.dto

import io.github.davibrasil05.playai.model.Game
import io.github.davibrasil05.playai.model.GameDetails

fun GameDto.toGame(): Game = Game(
    id = id,
    name = name,
    coverImageUrl = backgroundImage,
    rating = rating.takeIf { it > 0 }, // RAWG returns 0 when nobody has rated the game
    releaseYear = released?.take(4)?.toIntOrNull(),
    playtimeHours = playtime,
    platforms = platforms.orEmpty().map { it.platform.name },
    genres = genres.orEmpty().map { it.name },
)

fun GameDetailsDto.toGameDetails(screenshots: List<ScreenshotDto>): GameDetails = GameDetails(
    id = id,
    name = name,
    description = descriptionRaw.orEmpty().trim(),
    coverImageUrl = backgroundImage,
    rating = rating.takeIf { it > 0 },
    releaseYear = released?.take(4)?.toIntOrNull(),
    playtimeHours = playtime,
    developers = developers.orEmpty().map { it.name },
    genres = genres.orEmpty().map { it.name },
    platforms = platforms.orEmpty().map { it.platform.name },
    screenshotUrls = screenshots.map { it.image },
)
