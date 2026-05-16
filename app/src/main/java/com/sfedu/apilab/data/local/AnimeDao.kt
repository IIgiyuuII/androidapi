package com.sfedu.apilab.data.local

import androidx.room.*
import com.sfedu.apilab.data.model.AnimeEntity
import com.sfedu.apilab.data.model.CharacterEntity
import com.sfedu.apilab.data.model.RecommendationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnimeDao {

    // Аниме список
    @Query("SELECT * FROM anime_list WHERE isDetailed = 0 ORDER BY rank ASC")
    fun getAnimeList(): Flow<List<AnimeEntity>>

    @Query("SELECT * FROM anime_list WHERE title LIKE '%' || :query || '%'")
    fun searchAnime(query: String): Flow<List<AnimeEntity>>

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

    // Персонажи
    @Query("SELECT * FROM characters WHERE animeId = :animeId")
    fun getCharacters(animeId: Int): Flow<List<CharacterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacters(characters: List<CharacterEntity>)

    @Query("DELETE FROM characters WHERE animeId = :animeId")
    suspend fun deleteCharactersByAnimeId(animeId: Int)

    // Рекомендации
    @Query("SELECT * FROM recommendations WHERE animeId = :animeId")
    fun getRecommendations(animeId: Int): Flow<List<RecommendationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendations(recommendations: List<RecommendationEntity>)

    @Query("DELETE FROM recommendations WHERE animeId = :animeId")
    suspend fun deleteRecommendationsByAnimeId(animeId: Int)
}