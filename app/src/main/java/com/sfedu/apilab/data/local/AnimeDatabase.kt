package com.sfedu.apilab.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.sfedu.apilab.data.model.AnimeEntity
import com.sfedu.apilab.data.model.CharacterEntity
import com.sfedu.apilab.data.model.RecommendationEntity

@Database(
    entities = [
        AnimeEntity::class,
        CharacterEntity::class,
        RecommendationEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AnimeDatabase : RoomDatabase() {

    abstract fun animeDao(): AnimeDao

    companion object {
        @Volatile
        private var INSTANCE: AnimeDatabase? = null

        fun getDatabase(context: Context): AnimeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AnimeDatabase::class.java,
                    "anime_database"
                )
                    .fallbackToDestructiveMigration() // Для обновления версии
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}