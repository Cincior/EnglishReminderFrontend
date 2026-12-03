package pl.cincior.englishreminder.feature.words.presentation.list

import pl.cincior.englishreminder.core.presentation.UiText
import pl.cincior.englishreminder.feature.words.domain.model.UserCategory
import pl.cincior.englishreminder.feature.words.domain.model.UserWord

data class WordListUiState(
    val wordList: List<UserWord> = emptyList(),
    val categories: List<UserCategory> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshTriggered: Boolean = false,
    val error: UiText? = null,

    val isCategoryExpanded: Boolean = false,
    val category: UserCategory? = null
)
