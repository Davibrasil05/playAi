package io.github.davibrasil05.playai.ui.gamedetail

import io.github.davibrasil05.playai.model.GameDetails
import io.github.davibrasil05.playai.model.LibraryEntry

sealed interface GameDetailUiState {
    data object Loading : GameDetailUiState
    data class Success(
        val game: GameDetails,
        val libraryEntry: LibraryEntry?,
    ) : GameDetailUiState
    data object Error : GameDetailUiState
}
