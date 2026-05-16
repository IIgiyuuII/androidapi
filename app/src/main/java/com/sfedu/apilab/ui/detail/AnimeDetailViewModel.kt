package com.sfedu.apilab.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sfedu.apilab.data.model.AnimeEntity
import com.sfedu.apilab.data.model.CharacterEntity
import com.sfedu.apilab.data.model.RecommendationEntity
import com.sfedu.apilab.data.repository.AnimeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnimeDetailUiState(
    val anime: AnimeEntity? = null,
    val characters: List<CharacterEntity> = emptyList(),
    val recommendations: List<RecommendationEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class AnimeDetailViewModel(
    private val repository: AnimeRepository,
    private val animeId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimeDetailUiState())
    val uiState: StateFlow<AnimeDetailUiState> = _uiState.asStateFlow()

    init {
        loadAllData()
    }

    private fun loadAllData() {
        loadAnimeDetail()
        loadCharacters()
        loadRecommendations()
    }

    private fun loadAnimeDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            repository.getAnimeDetail(animeId)?.let { anime ->
                _uiState.update {
                    it.copy(
                        anime = anime,
                        isLoading = false
                    )
                }
            }

            try {
                repository.refreshAnimeDetail(animeId)
                repository.getAnimeDetail(animeId)?.let { anime ->
                    _uiState.update {
                        it.copy(
                            anime = anime,
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                if (_uiState.value.anime == null) {
                    _uiState.update {
                        it.copy(
                            error = "Не удалось загрузить данные: ${e.message}",
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    private fun loadCharacters() {
        viewModelScope.launch {
            repository.getCharacters(animeId).collect { characters ->
                _uiState.update { it.copy(characters = characters) }
            }
        }

        viewModelScope.launch {
            try {
                repository.refreshCharacters(animeId)
            } catch (e: Exception) {
                // Игнорируем ошибку, если уже есть кэшированные данные
            }
        }
    }

    private fun loadRecommendations() {
        viewModelScope.launch {
            repository.getRecommendations(animeId).collect { recommendations ->
                _uiState.update { it.copy(recommendations = recommendations) }
            }
        }

        viewModelScope.launch {
            try {
                repository.refreshRecommendations(animeId)
            } catch (e: Exception) {
                // Игнорируем ошибку
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    class Factory(
        private val repository: AnimeRepository,
        private val animeId: Int
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AnimeDetailViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AnimeDetailViewModel(repository, animeId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}