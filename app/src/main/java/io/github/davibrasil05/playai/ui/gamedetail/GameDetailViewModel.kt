package io.github.davibrasil05.playai.ui.gamedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.davibrasil05.playai.data.repository.GameRepository
import io.github.davibrasil05.playai.data.repository.LibraryRepository
import io.github.davibrasil05.playai.model.GameDetails
import io.github.davibrasil05.playai.model.GameStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

@HiltViewModel(assistedFactory = GameDetailViewModel.Factory::class)
class GameDetailViewModel @AssistedInject constructor(
    @Assisted private val gameId: Int,
    private val gameRepository: GameRepository,
    private val libraryRepository: LibraryRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(gameId: Int): GameDetailViewModel
    }

    // null while loading; success or failure once the RAWG request finishes
    private val gameResult = MutableStateFlow<Result<GameDetails>?>(null)

    val uiState: StateFlow<GameDetailUiState> = combine(
        gameResult,
        libraryRepository.observeEntry(gameId),
    ) { result, libraryEntry ->
        when {
            result == null -> GameDetailUiState.Loading
            result.isFailure -> GameDetailUiState.Error
            else -> GameDetailUiState.Success(result.getOrThrow(), libraryEntry)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameDetailUiState.Loading,
    )

    init {
        loadGame()
    }

    fun loadGame() {
        gameResult.value = null
        viewModelScope.launch {
            gameResult.value = try {
                Result.success(gameRepository.getGameDetails(gameId))
            } catch (e: IOException) {
                Result.failure(e)
            } catch (e: HttpException) {
                Result.failure(e)
            }
        }
    }

    /** Tapping the current status again removes the game from the library. */
    fun onStatusSelected(status: GameStatus) {
        val state = uiState.value as? GameDetailUiState.Success ?: return
        val newStatus = status.takeIf { it != state.libraryEntry?.status }
        viewModelScope.launch {
            libraryRepository.setStatus(state.game, newStatus)
        }
    }

    /** Tapping the current rating again clears it. */
    fun onRatingSelected(rating: Int) {
        val state = uiState.value as? GameDetailUiState.Success ?: return
        val newRating = rating.takeIf { it != state.libraryEntry?.userRating }
        viewModelScope.launch {
            libraryRepository.setRating(gameId, newRating)
        }
    }
}
