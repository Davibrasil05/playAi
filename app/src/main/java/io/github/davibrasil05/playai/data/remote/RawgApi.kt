package io.github.davibrasil05.playai.data.remote

import io.github.davibrasil05.playai.data.remote.dto.GameDetailsDto
import io.github.davibrasil05.playai.data.remote.dto.GamesResponseDto
import io.github.davibrasil05.playai.data.remote.dto.ScreenshotsResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RawgApi {

    @GET("games")
    suspend fun getGames(
        @Query("genres") genres: String? = null,
        @Query("platforms") platforms: String? = null,
        @Query("search") search: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): GamesResponseDto

    @GET("games/{id}")
    suspend fun getGameDetails(@Path("id") id: Int): GameDetailsDto

    @GET("games/{id}/screenshots")
    suspend fun getGameScreenshots(@Path("id") id: Int): ScreenshotsResponseDto
}
