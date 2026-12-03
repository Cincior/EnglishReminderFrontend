package pl.cincior.englishreminder.feature.words.domain.usecase

import pl.cincior.englishreminder.core.domain.model.Result
import pl.cincior.englishreminder.core.domain.model.error.WordError
import pl.cincior.englishreminder.feature.words.domain.repository.WordRepository
import javax.inject.Inject

class RefreshWordsUseCase @Inject constructor(
    private val wordRepository: WordRepository
) {
    suspend operator fun invoke(): Result<Unit, WordError> {
        val wordsResult = wordRepository.fetchUserWords()
        val categoriesResult = wordRepository.fetchUserCategories()
        return when {
            wordsResult is Result.Error -> wordsResult
            categoriesResult is Result.Error -> categoriesResult
            else -> wordsResult
        }
    }
}
