package pl.cincior.englishreminder.feature.words.presentation.category

import pl.cincior.englishreminder.core.presentation.UiText
import pl.cincior.englishreminder.feature.words.domain.model.UserCategory

data class CategoryListUiState(
    val categories: List<UserCategory> = emptyList(),
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val successMessage: UiText? = null,

    // Add category dialog
    val showAddCategoryDialog: Boolean = false,
    val newCategoryName: String = "",
    val isAddingCategory: Boolean = false,
    val addCategoryError: UiText? = null,

    // Edit/Delete category dialog
    val selectedCategoryForEdit: UserCategory? = null,
    val editCategoryName: String = "",
    val isUpdatingCategory: Boolean = false,
    val isDeletingCategory: Boolean = false,
    val editCategoryError: UiText? = null
)
