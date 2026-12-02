package io.github.davibrasil05.playai.data.repository

import io.github.davibrasil05.playai.data.remote.RawgApi
import io.github.davibrasil05.playai.data.remote.dto.toGame
import io.github.davibrasil05.playai.data.remote.dto.toGameDetails
import io.github.davibrasil05.playai.model.Game
import io.github.davibrasil05.playai.model.GameDetails
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

interface GameRepository {
    suspend fun getGames(genre: String? = null, platform: String? = null): List<Game>
    suspend fun getGameDetails(id: Int): GameDetails
}

class DefaultGameRepository @Inject constructor(
    private val api: RawgApi,
) : GameRepository {

    override suspend fun getGames(genre: String?, platform: String?): List<Game> =
        api.getGames(genres = genre, platforms = platform).results.map { it.toGame() }

    // Both requests run in parallel; the screen waits for the slower one, not for the sum
    override suspend fun getGameDetails(id: Int): GameDetails = coroutineScope {
        val details = async { api.getGameDetails(id) }
        val screenshots = async { api.getGameScreenshots(id) }
        details.await().toGameDetails(screenshots.await().results)
    }
}
