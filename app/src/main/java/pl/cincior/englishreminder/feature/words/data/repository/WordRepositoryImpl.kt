package pl.cincior.englishreminder.feature.words.data.repository

import android.util.Log
import com.apollographql.apollo.ApolloClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import pl.cincior.englishreminder.core.data.network.errorCode
import pl.cincior.englishreminder.core.di.qualifier.WordApolloClient
import pl.cincior.englishreminder.core.domain.model.Result
import pl.cincior.englishreminder.core.domain.model.error.WordError
import pl.cincior.englishreminder.feature.words.data.local.dao.CategoryDAO
import pl.cincior.englishreminder.feature.words.data.local.dao.WordDAO
import pl.cincior.englishreminder.feature.words.data.local.entity.CategoryEntity
import pl.cincior.englishreminder.feature.words.data.local.entity.WordEntity
import pl.cincior.englishreminder.feature.words.data.mapper.toWordError
import pl.cincior.englishreminder.feature.words.data.mapper.toWordException
import pl.cincior.englishreminder.feature.words.domain.model.AddWordResult
import pl.cincior.englishreminder.feature.words.domain.model.DeleteWordResult
import pl.cincior.englishreminder.feature.words.domain.model.ScheduleNotificationResult
import pl.cincior.englishreminder.feature.words.domain.model.TestWordResult
import pl.cincior.englishreminder.feature.words.domain.model.UpdateWordResult
import pl.cincior.englishreminder.feature.words.domain.model.UserCategory
import pl.cincior.englishreminder.feature.words.domain.model.UserWord
import pl.cincior.englishreminder.feature.words.domain.repository.WordRepository
import pl.cincior.englishreminder.words.graphql.AddCategoryMutation
import pl.cincior.englishreminder.words.graphql.AddWordMutation
import pl.cincior.englishreminder.words.graphql.DeleteCategoryMutation
import pl.cincior.englishreminder.words.graphql.DeleteWordMutation
import pl.cincior.englishreminder.words.graphql.GetUserCategoriesQuery
import pl.cincior.englishreminder.words.graphql.GetUserWordsQuery
import pl.cincior.englishreminder.words.graphql.ScheduleNotificationMutation
import pl.cincior.englishreminder.words.graphql.SetCategoryMutation
import pl.cincior.englishreminder.words.graphql.TestWordMutation
import pl.cincior.englishreminder.words.graphql.UpdateCategoryMutation
import pl.cincior.englishreminder.words.graphql.UpdateWordMutation
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WordRepositoryImpl @Inject constructor(
    @param:WordApolloClient private val apolloWordClient: ApolloClient,
    private val wordDAO: WordDAO,
    private val categoryDAO: CategoryDAO
) : WordRepository {

    override fun getUserWords(): Flow<Result<List<UserWord>, WordError>> {
        return wordDAO.getAllWords()
            .map<List<WordEntity>, Result<List<UserWord>, WordError>> { entities ->
                val userWords = entities.map { entity ->
                    UserWord(
                        id = entity.id,
                        word = entity.word,
                        translation = entity.translation,
                        insertDateTime = entity.insertDateTime,
                        category = UserCategory(entity.categoryId, entity.category),
                        memorizeChance = entity.memorizeChance,
                        correctAnswersCount = entity.correctAnswersCount,
                        incorrectAnswersCount = entity.incorrectAnswersCount,
                        averageTimeToAnswer = entity.averageTimeToAnswer,
                        scheduledNotificationsCount = entity.scheduledNotificationsCount
                    )
                }
                Result.Success(userWords)
            }
            .catch {
                emit(Result.Error(WordError.Data.LOCAL_STORAGE_ERROR))
            }
            .flowOn(Dispatchers.Default)
    }

    override suspend fun fetchUserWords(): Result<Unit, WordError> {
        val result = apolloWordClient.query(
            GetUserWordsQuery()
        ).execute()

        result.exception?.let { return Result.Error(it.toWordException()) }

        if (result.hasErrors()) {
            val mappedError = result.errorCode().toWordError()
            val error: WordError =
                if (mappedError != WordError.Data.UNKNOWN_ERROR) {
                    mappedError
                } else {
                    result.errors?.firstOrNull()?.message
                        ?.takeIf(String::isNotBlank)
                        ?.let(WordError::GraphQLMessage)
                        ?: mappedError
                }

            return Result.Error(error)
        }

        val payload = result.data?.getUserWords ?: return Result.Error(WordError.Data.UNKNOWN_ERROR)

        val userWords = payload.map { userWord ->
            UserWord(
                id = userWord.id,
                word = userWord.word,
                translation = userWord.translation,
                insertDateTime = userWord.insertDateTime,
                category = UserCategory(userWord.category.id, userWord.category.name),
                memorizeChance = userWord.memorizeChance.toFloat(),
                correctAnswersCount = userWord.correctAnswersCount,
                incorrectAnswersCount = userWord.incorrectAnswersCount,
                averageTimeToAnswer = userWord.averageTimeToAnswer,
                scheduledNotificationsCount = userWord.scheduledNotificationsCount
            )
        }
        wordDAO.syncWords(userWords.map { userWord ->
            WordEntity(
                id = userWord.id,
                word = userWord.word,
                translation = userWord.translation,
                insertDateTime = userWord.insertDateTime,
                category = userWord.category.name,
                categoryId = userWord.category.id,
                memorizeChance = userWord.memorizeChance,
                correctAnswersCount = userWord.correctAnswersCount,
                incorrectAnswersCount = userWord.incorrectAnswersCount,
                averageTimeToAnswer = userWord.averageTimeToAnswer,
                scheduledNotificationsCount = userWord.scheduledNotificationsCount
            )
        })
        return Result.Success(Unit)
    }

    override fun getUserWord(wordId: String): Flow<Result<UserWord, WordError>> {
        return wordDAO.getWordById(wordId)
            .map { entity ->
                if (entity != null) {
                    Result.Success(
                        UserWord(
                            id = entity.id,
                            word = entity.word,
                            translation = entity.translation,
                            insertDateTime = entity.insertDateTime,
                            category = UserCategory(entity.categoryId, entity.category),
                            memorizeChance = entity.memorizeChance,
                            correctAnswersCount = entity.correctAnswersCount,
                            incorrectAnswersCount = entity.incorrectAnswersCount,
                            averageTimeToAnswer = entity.averageTimeToAnswer,
                            scheduledNotificationsCount = entity.scheduledNotificationsCount
                        )
                    )
                } else {
                    Result.Error(WordError.Data.WORD_NOT_FOUND)
                }
            }
            .catch {
                emit(Result.Error(WordError.Data.LOCAL_STORAGE_ERROR))
            }
    }

    override suspend fun addWord(
        word: String,
        translation: String,
        forceDuplicate: Boolean,
        categoryId: String
    ): Result<AddWordResult, WordError> {
        val response = apolloWordClient.mutation(
            AddWordMutation(
                word = word,
                translation = translation,
                forceDuplicate = forceDuplicate,
                categoryId = categoryId
            )
        ).execute()

        response.exception?.let { return Result.Error(it.toWordException()) }
        if (response.hasErrors()) {
            return Result.Error(response.errorCode().toWordError())
        }

        val data = response.data?.addWord ?: return Result.Error(WordError.Data.UNKNOWN_ERROR)
        return Result.Success(
            AddWordResult(
                created = data.created,
                wordId = data.wordId,
                existingWordId = data.existingWordId
            )
        )
    }

    override suspend fun setCategory(
        wordId: String,
        category: UserCategory
    ): Result<Unit, WordError> {
        val response = apolloWordClient.mutation(
            SetCategoryMutation(
                wordId = wordId,
                categoryId = category.id
            )
        ).execute()

        response.exception?.let { return Result.Error(it.toWordException()) }
        if (response.hasErrors()) {
            return Result.Error(response.errorCode().toWordError())
        }

        wordDAO.updateCategory(wordId, category.id, category.name)
        return Result.Success(Unit)
    }

    override suspend fun scheduleNotification(
        wordId: String,
        scheduleTime: String
    ): Result<ScheduleNotificationResult, WordError> {
        Log.i("Time in repo", scheduleTime)
        val response = apolloWordClient.mutation(
            ScheduleNotificationMutation(
                wordId = wordId,
                scheduleTime = scheduleTime
            )
        ).execute()

        response.exception?.let { return Result.Error(it.toWordException()) }
        if (response.hasErrors()) {
            return Result.Error(response.errorCode().toWordError())
        }

        val payload = response.data?.scheduleNotification
        return if (payload != null) {
            wordDAO.incrementScheduledNotificationsCount(wordId)
            Result.Success(ScheduleNotificationResult(id = payload.wordId))
        } else {
            Result.Error(WordError.Data.FAILED_TO_SCHEDULE_NOTIFICATION)
        }
    }

    override suspend fun updateWord(
        wordId: String,
        newWord: String,
        newTranslation: String,
        categoryId: String
    ): Result<UpdateWordResult, WordError> {
        val response = apolloWordClient.mutation(
            UpdateWordMutation(
                wordId = wordId,
                word = newWord,
                translation = newTranslation,
                categoryId = categoryId
            )
        ).execute()

        response.exception?.let { return Result.Error(it.toWordException()) }
        if (response.hasErrors()) {
            return Result.Error(response.errorCode().toWordError())
        }

        val payload = response.data?.updateWord ?: return Result.Error(WordError.Data.UNKNOWN_ERROR)

        wordDAO.updateWord(wordId, payload.word, payload.translation)

        return Result.Success(
            UpdateWordResult(
                id = payload.wordId,
                word = payload.word,
                translation = payload.translation
            )
        )
    }

    override suspend fun deleteWord(wordId: String): Result<DeleteWordResult, WordError> {
        val response = apolloWordClient.mutation(
            DeleteWordMutation(wordId = wordId)
        ).execute()

        response.exception?.let { return Result.Error(it.toWordException()) }
        if (response.hasErrors()) {
            return Result.Error(response.errorCode().toWordError())
        }

        val payload = response.data?.deleteWord ?: return Result.Error(WordError.Data.UNKNOWN_ERROR)

        if (payload.deleted) {
            wordDAO.deleteWordById(wordId)
        }

        return Result.Success(
            DeleteWordResult(
                id = payload.wordId,
                deleted = payload.deleted
            )
        )
    }

    override suspend fun testWord(
        wordId: String,
        translation: String,
        timeToAnswer: Float
    ): Result<TestWordResult, WordError> {
        val response = apolloWordClient.mutation(
            TestWordMutation(
                wordId = wordId,
                translation = translation,
                timeToAnswer = timeToAnswer.toDouble()
            )
        ).execute()

        response.exception?.let { return Result.Error(it.toWordException()) }
        if (response.hasErrors()) {
            return Result.Error(response.errorCode().toWordError())
        }

        val payload = response.data?.testWord ?: return Result.Error(WordError.Data.UNKNOWN_ERROR)

        if (payload.isCorrect) {
            wordDAO.incrementCorrectAnswersCount(wordId)
        } else {
            wordDAO.incrementIncorrectAnswersCount(wordId)
        }

        return Result.Success(
            TestWordResult(
                id = payload.wordId,
                isCorrect = payload.isCorrect,
                testTime = payload.testTime
            )
        )
    }

    override fun getUserCategories(): Flow<Result<List<UserCategory>, WordError>> {
        return categoryDAO.getAllCategories()
            .map<List<CategoryEntity>, Result<List<UserCategory>, WordError>> { entities ->
                val categories = entities.map { entity ->
                    UserCategory(
                        id = entity.id,
                        name = entity.name,
                        isDefault = entity.isDefault
                    )
                }
                Result.Success(categories)
            }
            .catch {
                emit(Result.Error(WordError.Data.LOCAL_STORAGE_ERROR))
            }
    }

    override suspend fun fetchUserCategories(): Result<Unit, WordError> {
        val result = apolloWordClient.query(
            GetUserCategoriesQuery()
        ).execute()

        result.exception?.let { return Result.Error(it.toWordException()) }

        if (result.hasErrors()) {
            return Result.Error(result.errorCode().toWordError())
        }

        val payload = result.data?.getUserCategories ?: return Result.Error(WordError.Data.UNKNOWN_ERROR)

        val categories = payload.map { cat ->
            CategoryEntity(
                id = cat.id,
                name = cat.name,
                isDefault = cat.isDefault
            )
        }
        categoryDAO.syncCategories(categories)
        return Result.Success(Unit)
    }

    override suspend fun addCategory(name: String): Result<UserCategory, WordError> {
        val response = apolloWordClient.mutation(
            AddCategoryMutation(name = name)
        ).execute()

        response.exception?.let { return Result.Error(it.toWordException()) }
        if (response.hasErrors()) {
            return Result.Error(response.errorCode().toWordError())
        }

        val payload = response.data?.addCategory ?: return Result.Error(WordError.Data.UNKNOWN_ERROR)

        val categoryEntity = CategoryEntity(
            id = payload.id,
            name = payload.name,
            isDefault = payload.isDefault
        )
        categoryDAO.insertCategory(categoryEntity)

        return Result.Success(
            UserCategory(
                id = payload.id,
                name = payload.name,
                isDefault = payload.isDefault
            )
        )
    }

    override suspend fun updateCategory(categoryId: String, name: String): Result<UserCategory, WordError> {
        val response = apolloWordClient.mutation(
            UpdateCategoryMutation(categoryId = categoryId, name = name)
        ).execute()

        response.exception?.let { return Result.Error(it.toWordException()) }
        if (response.hasErrors()) {
            return Result.Error(response.errorCode().toWordError())
        }

        val payload = response.data?.updateCategory ?: return Result.Error(WordError.Data.UNKNOWN_ERROR)

        categoryDAO.updateCategory(payload.id, payload.name)

        return Result.Success(
            UserCategory(
                id = payload.id,
                name = payload.name,
                isDefault = payload.isDefault
            )
        )
    }

    override suspend fun deleteCategory(categoryId: String): Result<Unit, WordError> {
        val response = apolloWordClient.mutation(
            DeleteCategoryMutation(categoryId = categoryId)
        ).execute()

        response.exception?.let { return Result.Error(it.toWordException()) }
        if (response.hasErrors()) {
            return Result.Error(response.errorCode().toWordError())
        }

        val payload = response.data?.deleteCategory ?: return Result.Error(WordError.Data.UNKNOWN_ERROR)

        if (payload.deleted) {
            categoryDAO.deleteCategoryById(categoryId)
        }

        return Result.Success(Unit)
    }

}
