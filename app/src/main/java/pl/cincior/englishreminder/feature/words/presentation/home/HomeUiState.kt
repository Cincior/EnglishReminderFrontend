package pl.cincior.englishreminder.feature.words.presentation.home

import pl.cincior.englishreminder.core.presentation.UiText
import pl.cincior.englishreminder.feature.words.domain.model.UserCategory
import pl.cincior.englishreminder.feature.words.domain.model.UserWord

data class HomeUiState(
    val userWords: List<UserWord> = emptyList(),
    val attentionWords: List<UserWord> = emptyList(),
    val categories: List<UserCategory> = emptyList(),
    val nickName: String = "",
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: UiText? = null,

    // Category dialog state
    val showAddCategoryDialog: Boolean = false,
    val newCategoryName: String = "",
    val isAddingCategory: Boolean = false,
    val categoryError: UiText? = null,
    val categorySuccessMessage: UiText? = null
)
