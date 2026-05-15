package com.sfedu.apilab.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.sfedu.apilab.data.local.Converters
import com.google.gson.annotations.SerializedName

// Модели для Retrofit (сетевые ответы)
data class AnimeResponse(
    val data: List<AnimeNetwork>
)

data class AnimeDetailResponse(
    val data: AnimeDetailNetwork
)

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
    val images: ImagesNetwork?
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

// Модели для Room (локальная база данных)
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