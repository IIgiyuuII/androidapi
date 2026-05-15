package com.sfedu.apilab.data.remote

import com.sfedu.apilab.data.model.AnimeDetailResponse
import com.sfedu.apilab.data.model.AnimeResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface JikanApiService {

    @GET("top/anime")
    suspend fun getTopAnime(): Response<AnimeResponse>

    @GET("anime/{id}")
    suspend fun getAnimeById(
        @Path("id") animeId: Int
    ): Response<AnimeDetailResponse>
}