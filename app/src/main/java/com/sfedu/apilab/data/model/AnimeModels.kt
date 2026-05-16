package com.sfedu.apilab.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.sfedu.apilab.data.local.Converters
import com.google.gson.annotations.SerializedName

// Основные ответы API
data class AnimeResponse(
    val data: List<AnimeNetwork>,
    val pagination: Pagination?
)

data class Pagination(
    @SerializedName("last_visible_page")
    val lastVisiblePage: Int,
    @SerializedName("has_next_page")
    val hasNextPage: Boolean,
    @SerializedName("current_page")
    val currentPage: Int,
    val items: Items?
)

data class Items(
    val count: Int,
    val total: Int,
    @SerializedName("per_page")
    val perPage: Int
)

data class AnimeDetailResponse(
    val data: AnimeDetailNetwork
)

data class CharactersResponse(
    val data: List<CharacterNetwork>
)

data class RecommendationsResponse(
    val data: List<RecommendationNetwork>
)

// Сетевые модели
data class AnimeNetwork(
    @SerializedName("mal_id")
    val malId: Int,
    val title: String,
    @SerializedName("title_english")
    val titleEnglish: String?,
    val synopsis: String?,
    val type: String?,
    val episodes: Int?,
    val status: String?,
    val score: Double?,
    val rank: Int?,
    val popularity: Int?,
    val images: ImagesNetwork?
)

data class AnimeDetailNetwork(
    @SerializedName("mal_id")
    val malId: Int,
    val title: String,
    @SerializedName("title_english")
    val titleEnglish: String?,
    @SerializedName("title_japanese")
    val titleJapanese: String?,
    val synopsis: String?,
    val type: String?,
    val episodes: Int?,
    val status: String?,
    val score: Double?,
    val rank: Int?,
    val popularity: Int?,
    val members: Int?,
    val favorites: Int?,
    val duration: String?,
    val rating: String?,
    val season: String?,
    val year: Int?,
    val genres: List<GenreNetwork>?,
    val studios: List<StudioNetwork>?,
    val images: ImagesNetwork?,
    val trailer: TrailerNetwork?
)

data class TrailerNetwork(
    @SerializedName("youtube_id")
    val youtubeId: String?,
    val url: String?,
    @SerializedName("embed_url")
    val embedUrl: String?
)

data class ImagesNetwork(
    val jpg: ImageUrlsNetwork?
)

data class ImageUrlsNetwork(
    @SerializedName("image_url")
    val imageUrl: String?,
    @SerializedName("large_image_url")
    val largeImageUrl: String?
)

data class GenreNetwork(
    @SerializedName("mal_id")
    val malId: Int,
    val name: String
)

data class StudioNetwork(
    @SerializedName("mal_id")
    val malId: Int,
    val name: String
)

data class CharacterNetwork(
    val character: CharacterData?,
    val role: String?,
    @SerializedName("voice_actors")
    val voiceActors: List<VoiceActorNetwork>?
)

data class CharacterData(
    @SerializedName("mal_id")
    val malId: Int,
    val name: String?,
    val images: CharacterImages?
)

data class CharacterImages(
    val jpg: ImageUrlsNetwork?
)

data class VoiceActorNetwork(
    val person: PersonData?,
    val language: String?
)

data class PersonData(
    @SerializedName("mal_id")
    val malId: Int,
    val name: String?,
    val images: CharacterImages?
)

data class RecommendationNetwork(
    val entry: AnimeNetwork?,
    val votes: Int?
)

// Модели для Room
@Entity(tableName = "anime_list")
data class AnimeEntity(
    @PrimaryKey
    val malId: Int,
    val title: String,
    val titleEnglish: String?,
    val synopsis: String?,
    val type: String?,
    val episodes: Int?,
    val status: String?,
    val score: Double?,
    val rank: Int?,
    val popularity: Int?,
    val imageUrl: String?,
    val largeImageUrl: String?,
    val titleJapanese: String?,
    val members: Int?,
    val favorites: Int?,
    val duration: String?,
    val rating: String?,
    val season: String?,
    val year: Int?,
    @TypeConverters(Converters::class)
    val genres: List<String>?,
    @TypeConverters(Converters::class)
    val studios: List<String>?,
    val isDetailed: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey
    val malId: Int,
    val animeId: Int,
    val name: String?,
    val role: String?,
    val imageUrl: String?,
    val voiceActorName: String?,
    val voiceActorLanguage: String?
)

@Entity(tableName = "recommendations")
data class RecommendationEntity(
    @PrimaryKey
    val malId: Int,
    val animeId: Int,
    val title: String?,
    val imageUrl: String?,
    val votes: Int?
)