package com.sfedu.apilab.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sfedu.apilab.data.model.AnimeEntity
import com.sfedu.apilab.data.repository.AnimeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AnimeListUiState(
    val animeList: List<AnimeEntity> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null
)

class AnimeListViewModel(
    private val repository: AnimeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimeListUiState())
    val uiState: StateFlow<AnimeListUiState> = _uiState.asStateFlow()

    init {
        loadAnimeList()
    }

    fun loadAnimeList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Наблюдаем за данными из Room
            repository.getAnimeList().collect { animeList ->
                _uiState.update {
                    it.copy(
                        animeList = animeList,
                        isLoading = false
                    )
                }
            }
        }

        // Загружаем свежие данные из сети
        refreshAnimeList()
    }

    fun refreshAnimeList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            try {
                repository.refreshAnimeList()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "Не удалось обновить список: ${e.message}",
                        isRefreshing = false
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    class Factory(
        private val repository: AnimeRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AnimeListViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AnimeListViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}