package com.sfedu.apilab.data.local

import androidx.room.*
import com.sfedu.apilab.data.model.AnimeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnimeDao {

    @Query("SELECT * FROM anime_list WHERE isDetailed = 0 ORDER BY rank ASC")
    fun getAnimeList(): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime_list WHERE malId = :animeId")
    suspend fun getAnimeById(animeId: Int): AnimeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnimeList(animeList: List<AnimeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnimeDetail(anime: AnimeEntity)

    @Query("DELETE FROM anime_list WHERE isDetailed = 0")
    suspend fun deleteAllAnimeList()

    @Query("SELECT COUNT(*) FROM anime_list WHERE isDetailed = 0")
    suspend fun getAnimeListCount(): Int
}