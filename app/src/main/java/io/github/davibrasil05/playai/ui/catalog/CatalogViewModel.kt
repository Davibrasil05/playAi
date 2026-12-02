package io.github.davibrasil05.playai.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.davibrasil05.playai.data.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val repository: GameRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<CatalogUiState>(CatalogUiState.Loading)
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    init {
        loadGames()
    }

    fun loadGames() {
        _uiState.value = CatalogUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                CatalogUiState.Success(repository.getGames())
            } catch (e: IOException) {
                CatalogUiState.Error
            } catch (e: HttpException) {
                CatalogUiState.Error
            }
        }
    }
}
