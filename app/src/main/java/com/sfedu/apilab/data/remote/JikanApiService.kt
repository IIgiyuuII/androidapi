package com.sfedu.apilab.data.remote

import com.sfedu.apilab.data.model.*
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface JikanApiService {

    // Получить топ аниме
    @GET("top/anime")
    suspend fun getTopAnime(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 25,
        //@Query("type") type: String = "tv"  // Фильтр: tv, movie, ova, special, ona, music
    ): Response<AnimeResponse>

    // Поиск аниме по названию
    @GET("anime")
    suspend fun searchAnime(
        @Query("q") query: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 25
    ): Response<AnimeResponse>

    // Получить детальную информацию об аниме
    @GET("anime/{id}")
    suspend fun getAnimeById(
        @Path("id") animeId: Int
    ): Response<AnimeDetailResponse>

    // Получить персонажей аниме
    @GET("anime/{id}/characters")
    suspend fun getAnimeCharacters(
        @Path("id") animeId: Int
    ): Response<CharactersResponse>

    // Получить рекомендации для аниме
    @GET("anime/{id}/recommendations")
    suspend fun getAnimeRecommendations(
        @Path("id") animeId: Int
    ): Response<RecommendationsResponse>
}