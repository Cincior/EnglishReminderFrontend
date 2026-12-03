package pl.cincior.englishreminder.feature.words.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey val id: String,
    val word: String,
    val translation: String,
    val insertDateTime: String,
    val category: String = "NOT_LEARNED",
    @ColumnInfo(defaultValue = "") val categoryId: String = "",
    val memorizeChance: Float,
    val correctAnswersCount: Int = 0,
    val incorrectAnswersCount: Int = 0,
    val averageTimeToAnswer: Double = 0.0,
    @ColumnInfo(defaultValue = "0") val scheduledNotificationsCount: Int = 0
)
