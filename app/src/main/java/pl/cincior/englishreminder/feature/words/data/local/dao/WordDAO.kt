package pl.cincior.englishreminder.feature.words.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import pl.cincior.englishreminder.feature.words.data.local.entity.WordEntity

@Dao
interface WordDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<WordEntity>)

    @Query("DELETE FROM words WHERE id NOT IN (:serverIds)")
    suspend fun deleteWordsNotIn(serverIds: List<String>)

    @Query("DELETE FROM words")
    suspend fun deleteAllWords()

    @Transaction
    suspend fun syncWords(words: List<WordEntity>) {
        if (words.isEmpty()) {
            deleteAllWords()
        } else {
            val serverIds = words.map { it.id }
            deleteWordsNotIn(serverIds)
            insertWords(words)
        }
    }

    @Query("SELECT * FROM words")
    fun getAllWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE id = :wordId")
    fun getWordById(wordId: String): Flow<WordEntity?>

    @Query("UPDATE words SET word = :word, translation = :translation WHERE id = :wordId")
    suspend fun updateWord(wordId: String, word: String, translation: String)

    @Query("UPDATE words SET category = :categoryName, categoryId = :categoryId WHERE id = :wordId")
    suspend fun updateCategory(wordId: String, categoryId: String, categoryName: String)

    @Query(
        "UPDATE words SET scheduledNotificationsCount = scheduledNotificationsCount + 1 WHERE id = :wordId"
    )
    suspend fun incrementScheduledNotificationsCount(wordId: String)

    @Query("UPDATE words SET correctAnswersCount = correctAnswersCount + 1 WHERE id = :wordId")
    suspend fun incrementCorrectAnswersCount(wordId: String)

    @Query("UPDATE words SET incorrectAnswersCount = incorrectAnswersCount + 1 WHERE id = :wordId")
    suspend fun incrementIncorrectAnswersCount(wordId: String)

    @Query("DELETE FROM words WHERE id = :wordId")
    suspend fun deleteWordById(wordId: String)
}
