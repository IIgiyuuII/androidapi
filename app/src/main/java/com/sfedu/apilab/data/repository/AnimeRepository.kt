package com.sfedu.apilab.data.repository

import com.sfedu.apilab.data.local.AnimeDao
import com.sfedu.apilab.data.model.*
import com.sfedu.apilab.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class AnimeRepository(
    private val animeDao: AnimeDao
) {

    private val apiService = RetrofitClient.apiService

    // Аниме список
    fun getAnimeList(): Flow<List<AnimeEntity>> = animeDao.getAnimeList()

    fun searchAnime(query: String): Flow<List<AnimeEntity>> = animeDao.searchAnime(query)

    suspend fun getAnimeDetail(animeId: Int): AnimeEntity? {
        return animeDao.getAnimeById(animeId)
    }

    // Персонажи
    fun getCharacters(animeId: Int): Flow<List<CharacterEntity>> =
        animeDao.getCharacters(animeId)

    // Рекомендации
    fun getRecommendations(animeId: Int): Flow<List<RecommendationEntity>> =
        animeDao.getRecommendations(animeId)

    // Обновление данных - загружаем 3 страницы = 75 аниме
    suspend fun refreshAnimeList() {
        try {
            val allAnime = mutableListOf<AnimeEntity>()

            for (page in 1..3) {
                val response = apiService.getTopAnime(page = page, limit = 25)
                if (response.isSuccessful) {
                    val animeList = response.body()?.data
                        ?.filter { it.rank != null }  // Только с рангом
                        ?.map { it.toEntity() }
                        ?: emptyList()
                    allAnime.addAll(animeList)
                }
            }

            if (allAnime.isNotEmpty()) {
                val sortedAnime = allAnime.sortedBy { it.rank ?: Int.MAX_VALUE }
                animeDao.deleteAllAnimeList()
                animeDao.insertAnimeList(sortedAnime)
            } else {
                throw IOException("Не удалось загрузить список аниме")
            }
        } catch (e: Exception) {
            if (animeDao.getAnimeListCount() == 0) {
                throw IOException("Нет данных в кэше и нет подключения к сети", e)
            }
        }
    }

    suspend fun searchAnimeOnline(query: String) {
        try {
            val response = apiService.searchAnime(query)
            if (response.isSuccessful) {
                val animeList = response.body()?.data?.map { it.toEntity() } ?: emptyList()
                animeDao.deleteAllAnimeList()
                animeDao.insertAnimeList(animeList)
            }
        } catch (e: Exception) {
            throw IOException("Ошибка поиска: ${e.message}", e)
        }
    }

    suspend fun refreshAnimeDetail(animeId: Int) {
        try {
            val response = apiService.getAnimeById(animeId)
            if (response.isSuccessful) {
                response.body()?.data?.let { animeDetail ->
                    val entity = animeDetail.toEntity()
                    animeDao.insertAnimeDetail(entity)
                }
            } else {
                throw IOException("Ошибка загрузки деталей: ${response.message()}")
            }
        } catch (e: Exception) {
            if (animeDao.getAnimeById(animeId)?.isDetailed != true) {
                throw IOException("Нет детальной информации в кэше", e)
            }
        }
    }

    suspend fun refreshCharacters(animeId: Int) {
        try {
            val response = apiService.getAnimeCharacters(animeId)
            if (response.isSuccessful) {
                val characters = response.body()?.data?.map { it.toEntity(animeId) } ?: emptyList()
                animeDao.deleteCharactersByAnimeId(animeId)
                animeDao.insertCharacters(characters)
            }
        } catch (e: Exception) {
            throw IOException("Ошибка загрузки персонажей: ${e.message}", e)
        }
    }

    suspend fun refreshRecommendations(animeId: Int) {
        try {
            val response = apiService.getAnimeRecommendations(animeId)
            if (response.isSuccessful) {
                val recommendations = response.body()?.data?.map { it.toEntity(animeId) }
                    ?: emptyList()
                animeDao.deleteRecommendationsByAnimeId(animeId)
                animeDao.insertRecommendations(recommendations)
            }
        } catch (e: Exception) {
            throw IOException("Ошибка загрузки рекомендаций: ${e.message}", e)
        }
    }
}

// Конвертеры (остаются без изменений)
fun AnimeNetwork.toEntity() = AnimeEntity(
    malId = malId,
    title = title,
    titleEnglish = titleEnglish,
    synopsis = synopsis,
    type = type,
    episodes = episodes,
    status = status,
    score = score,
    rank = rank,
    popularity = popularity,
    imageUrl = images?.jpg?.imageUrl,
    largeImageUrl = images?.jpg?.largeImageUrl,
    titleJapanese = null,
    members = null,
    favorites = null,
    duration = null,
    rating = null,
    season = null,
    year = null,
    genres = null,
    studios = null,
    isDetailed = false
)

fun AnimeDetailNetwork.toEntity() = AnimeEntity(
    malId = malId,
    title = title,
    titleEnglish = titleEnglish,
    synopsis = synopsis,
    type = type,
    episodes = episodes,
    status = status,
    score = score,
    rank = rank,
    popularity = popularity,
    imageUrl = images?.jpg?.imageUrl,
    largeImageUrl = images?.jpg?.largeImageUrl,
    titleJapanese = titleJapanese,
    members = members,
    favorites = favorites,
    duration = duration,
    rating = rating,
    season = season,
    year = year,
    genres = genres?.map { it.name },
    studios = studios?.map { it.name },
    isDetailed = true
)

fun CharacterNetwork.toEntity(animeId: Int) = CharacterEntity(
    malId = character?.malId ?: 0,
    animeId = animeId,
    name = character?.name,
    role = role,
    imageUrl = character?.images?.jpg?.imageUrl,
    voiceActorName = voiceActors?.firstOrNull()?.person?.name,
    voiceActorLanguage = voiceActors?.firstOrNull()?.language
)

fun RecommendationNetwork.toEntity(animeId: Int) = RecommendationEntity(
    malId = entry?.malId ?: 0,
    animeId = animeId,
    title = entry?.title,
    imageUrl = entry?.images?.jpg?.imageUrl,
    votes = votes
)