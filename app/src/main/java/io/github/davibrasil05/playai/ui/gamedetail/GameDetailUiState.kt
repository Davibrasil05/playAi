package io.github.davibrasil05.playai.ui.gamedetail

import io.github.davibrasil05.playai.model.GameDetails

sealed interface GameDetailUiState {
    data object Loading : GameDetailUiState
    data class Success(val game: GameDetails) : GameDetailUiState
    data object Error : GameDetailUiState
}
