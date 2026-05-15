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

    fun getAnimeList(): Flow<List<AnimeEntity>> = animeDao.getAnimeList()

    suspend fun getAnimeDetail(animeId: Int): AnimeEntity? {
        return animeDao.getAnimeById(animeId)
    }

    suspend fun refreshAnimeList() {
        try {
            val response = apiService.getTopAnime()
            if (response.isSuccessful) {
                val animeList = response.body()?.data?.map { it.toEntity() } ?: emptyList()
                animeDao.deleteAllAnimeList()
                animeDao.insertAnimeList(animeList)
            } else {
                throw IOException("Ошибка загрузки: ${response.message()}")
            }
        } catch (e: Exception) {
            // Если нет сети, используем кэшированные данные
            if (animeDao.getAnimeListCount() == 0) {
                throw IOException("Нет данных в кэше и нет подключения к сети", e)
            }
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
            // Проверяем, есть ли кэшированные данные
            if (animeDao.getAnimeById(animeId)?.isDetailed != true) {
                throw IOException("Нет детальной информации в кэше", e)
            }
        }
    }
}

// Расширения для конвертации сетевых моделей в сущности Room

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
    // Поля, которых нет в AnimeNetwork, заполняем null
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