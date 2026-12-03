package pl.cincior.englishreminder.feature.words.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import pl.cincior.englishreminder.feature.words.data.local.dao.CategoryDAO
import pl.cincior.englishreminder.feature.words.data.local.dao.WordDAO
import pl.cincior.englishreminder.feature.words.data.local.entity.CategoryEntity
import pl.cincior.englishreminder.feature.words.data.local.entity.WordEntity

@Database(entities = [WordEntity::class, CategoryEntity::class], version = 8, exportSchema = false)
abstract class WordDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDAO
    abstract fun categoryDao(): CategoryDAO
}
