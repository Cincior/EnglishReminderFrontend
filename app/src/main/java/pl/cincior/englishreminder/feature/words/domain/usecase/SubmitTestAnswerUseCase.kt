package pl.cincior.englishreminder.feature.words.domain.usecase

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import pl.cincior.englishreminder.core.di.qualifier.ApplicationScope
import pl.cincior.englishreminder.core.domain.model.Result
import pl.cincior.englishreminder.core.domain.model.error.WordError
import pl.cincior.englishreminder.feature.words.domain.model.TestWordResult
import pl.cincior.englishreminder.feature.words.domain.repository.WordRepository
import javax.inject.Inject

class SubmitTestAnswerUseCase @Inject constructor(
    private val wordRepository: WordRepository,
    @param:ApplicationScope private val externalScope: CoroutineScope
) {
    suspend operator fun invoke(
        wordId: String,
        translation: String,
        timeToAnswer: Float
    ): Result<TestWordResult, WordError> {
        val result = wordRepository.testWord(
            wordId = wordId,
            translation = translation,
            timeToAnswer = timeToAnswer
        )
        if (result is Result.Success) {
            externalScope.launch {
                wordRepository.fetchUserWords()
            }
        }
        return result
    }
}
