package pl.cincior.englishreminder.feature.words.presentation.attention

import pl.cincior.englishreminder.core.presentation.UiText
import pl.cincior.englishreminder.feature.words.domain.model.UserWord

data class AttentionWordsUiState(
    val words: List<UserWord> = emptyList(),
    val isLoading: Boolean = false,
    val error: UiText? = null
)
