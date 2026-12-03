package pl.cincior.englishreminder.feature.words.domain.usecase

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import pl.cincior.englishreminder.core.di.qualifier.ApplicationScope
import pl.cincior.englishreminder.core.domain.model.Result
import pl.cincior.englishreminder.core.domain.model.error.WordError
import pl.cincior.englishreminder.feature.words.domain.model.AddWordResult
import pl.cincior.englishreminder.feature.words.domain.repository.WordRepository
import javax.inject.Inject

data class AddWordParams(
    val word: String,
    val translation: String,
    val forceDuplicate: Boolean,
    val categoryId: String,
    val scheduleNotification: Boolean = false,
    val scheduleTimeIso: String? = null
)

class AddWordUseCase @Inject constructor(
    private val wordRepository: WordRepository,
    @param:ApplicationScope private val externalScope: CoroutineScope
) {
    suspend operator fun invoke(params: AddWordParams): Result<AddWordResult, WordError> {
        val addResult = wordRepository.addWord(
            word = params.word,
            translation = params.translation,
            forceDuplicate = params.forceDuplicate,
            categoryId = params.categoryId
        )

        if (addResult is Result.Success) {
            val wordData = addResult.data
            if (wordData.created) {
                var notificationFailed = false
                if (wordData.wordId != null && params.scheduleNotification && params.scheduleTimeIso != null) {
                    val notificationResult = wordRepository.scheduleNotification(
                        wordId = wordData.wordId,
                        scheduleTime = params.scheduleTimeIso
                    )
                    if (notificationResult is Result.Error) {
                        notificationFailed = true
                    }
                }
                externalScope.launch {
                    wordRepository.fetchUserWords()
                }
                return Result.Success(
                    wordData.copy(notificationFailed = notificationFailed)
                )
            }
        }
        return addResult
    }
}
