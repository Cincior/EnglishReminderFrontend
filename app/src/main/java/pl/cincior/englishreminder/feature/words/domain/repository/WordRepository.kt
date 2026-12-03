package pl.cincior.englishreminder.feature.words.domain.repository

import kotlinx.coroutines.flow.Flow
import pl.cincior.englishreminder.core.domain.model.Result
import pl.cincior.englishreminder.core.domain.model.error.WordError
import pl.cincior.englishreminder.feature.words.domain.model.AddWordResult
import pl.cincior.englishreminder.feature.words.domain.model.DeleteWordResult
import pl.cincior.englishreminder.feature.words.domain.model.ScheduleNotificationResult
import pl.cincior.englishreminder.feature.words.domain.model.TestWordResult
import pl.cincior.englishreminder.feature.words.domain.model.UpdateWordResult
import pl.cincior.englishreminder.feature.words.domain.model.UserCategory
import pl.cincior.englishreminder.feature.words.domain.model.UserWord

interface WordRepository {
    fun getUserWords(): Flow<Result<List<UserWord>, WordError>>
    suspend fun fetchUserWords(): Result<Unit, WordError>
    fun getUserWord(wordId: String): Flow<Result<UserWord, WordError>>
    suspend fun addWord(word: String, translation: String, forceDuplicate: Boolean, categoryId: String): Result<AddWordResult, WordError>
    suspend fun setCategory(wordId: String, category: UserCategory): Result<Unit, WordError>
    suspend fun updateWord(wordId: String, newWord: String, newTranslation: String, categoryId: String): Result<UpdateWordResult, WordError>
    suspend fun deleteWord(wordId: String): Result<DeleteWordResult, WordError>
    suspend fun testWord(
        wordId: String,
        translation: String,
        timeToAnswer: Float
    ): Result<TestWordResult, WordError>
    suspend fun scheduleNotification(wordId: String, scheduleTime: String): Result<ScheduleNotificationResult, WordError>

    fun getUserCategories(): Flow<Result<List<UserCategory>, WordError>>
    suspend fun fetchUserCategories(): Result<Unit, WordError>
    suspend fun addCategory(name: String): Result<UserCategory, WordError>
    suspend fun updateCategory(categoryId: String, name: String): Result<UserCategory, WordError>
    suspend fun deleteCategory(categoryId: String): Result<Unit, WordError>
}
