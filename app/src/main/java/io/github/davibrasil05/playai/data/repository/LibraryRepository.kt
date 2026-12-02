package io.github.davibrasil05.playai.data.repository

import io.github.davibrasil05.playai.data.local.LibraryDao
import io.github.davibrasil05.playai.data.local.LibraryEntryEntity
import io.github.davibrasil05.playai.data.local.toLibraryEntry
import io.github.davibrasil05.playai.model.GameDetails
import io.github.davibrasil05.playai.model.GameStatus
import io.github.davibrasil05.playai.model.LibraryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface LibraryRepository {
    fun observeEntry(gameId: Int): Flow<LibraryEntry?>
    fun observeLibrary(): Flow<List<LibraryEntry>>

    /** Saves the game with this status, or removes it from the library when [status] is null. */
    suspend fun setStatus(game: GameDetails, status: GameStatus?)

    suspend fun setRating(gameId: Int, rating: Int?)
}

class DefaultLibraryRepository @Inject constructor(
    private val dao: LibraryDao,
) : LibraryRepository {

    override fun observeEntry(gameId: Int): Flow<LibraryEntry?> =
        dao.observeEntry(gameId).map { it?.toLibraryEntry() }

    override fun observeLibrary(): Flow<List<LibraryEntry>> =
        dao.observeAll().map { entries -> entries.map { it.toLibraryEntry() } }

    override suspend fun setStatus(game: GameDetails, status: GameStatus?) {
        if (status == null) {
            dao.delete(game.id)
            return
        }
        val current = dao.observeEntry(game.id).first()
        dao.upsert(
            LibraryEntryEntity(
                gameId = game.id,
                name = game.name,
                coverImageUrl = game.coverImageUrl,
                genres = game.genres,
                status = status,
                // Only completed games can keep a rating
                userRating = current?.userRating.takeIf { status == GameStatus.COMPLETED },
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun setRating(gameId: Int, rating: Int?) {
        val current = dao.observeEntry(gameId).first() ?: return
        if (current.status != GameStatus.COMPLETED) return
        dao.upsert(current.copy(userRating = rating, updatedAt = System.currentTimeMillis()))
    }
}
