package io.github.davibrasil05.playai.ui.gamedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.davibrasil05.playai.data.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

@HiltViewModel(assistedFactory = GameDetailViewModel.Factory::class)
class GameDetailViewModel @AssistedInject constructor(
    @Assisted private val gameId: Int,
    private val repository: GameRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(gameId: Int): GameDetailViewModel
    }

    private val _uiState = MutableStateFlow<GameDetailUiState>(GameDetailUiState.Loading)
    val uiState: StateFlow<GameDetailUiState> = _uiState.asStateFlow()

    init {
        loadGame()
    }

    fun loadGame() {
        _uiState.value = GameDetailUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                GameDetailUiState.Success(repository.getGameDetails(gameId))
            } catch (e: IOException) {
                GameDetailUiState.Error
            } catch (e: HttpException) {
                GameDetailUiState.Error
            }
        }
    }
}
