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
    val error: String? = null,
    val searchQuery: String = ""
)

class AnimeListViewModel(
    private val repository: AnimeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimeListUiState())
    val uiState: StateFlow<AnimeListUiState> = _uiState.asStateFlow()

    private var isFirstLoad = true

    init {
        loadAnimeList()
    }

    fun loadAnimeList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            repository.getAnimeList().collect { animeList ->
                _uiState.update {
                    it.copy(
                        animeList = animeList,
                        isLoading = false
                    )
                }
            }
        }

        // Загружаем из сети только при первом запуске
        if (isFirstLoad) {
            refreshAnimeList()
            isFirstLoad = false
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }

        if (query.isBlank()) {
            loadAnimeList()
        } else {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                repository.searchAnime(query).collect { animeList ->
                    _uiState.update {
                        it.copy(
                            animeList = animeList,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun searchAnime(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repository.searchAnimeOnline(query)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "Ошибка поиска: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun refreshAnimeList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            try {
                repository.refreshAnimeList()
                _uiState.update { it.copy(isRefreshing = false) }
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