package pl.cincior.englishreminder.feature.words.presentation.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.cincior.englishreminder.core.domain.model.Result
import pl.cincior.englishreminder.core.presentation.UiText
import pl.cincior.englishreminder.core.presentation.asUiText
import pl.cincior.englishreminder.feature.words.domain.model.UserCategory
import pl.cincior.englishreminder.feature.words.domain.repository.WordRepository
import pl.cincior.englishreminder.feature.words.domain.usecase.RefreshWordsUseCase
import javax.inject.Inject

@HiltViewModel
class CategoryListViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val refreshWordsUseCase: RefreshWordsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryListUiState())
    val uiState: StateFlow<CategoryListUiState> = _uiState.asStateFlow()

    init {
        subscribeCategories()
        refreshCategories()
    }

    private fun subscribeCategories() {
        viewModelScope.launch {
            wordRepository.getUserCategories().collect { result ->
                when (result) {
                    is Result.Success -> _uiState.update { it.copy(categories = result.data, error = null) }
                    is Result.Error -> _uiState.update { it.copy(error = result.error.asUiText()) }
                }
            }
        }
    }

    fun refreshCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = wordRepository.fetchUserCategories()) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.error.asUiText()) }
            }
        }
    }

    // --- ADD CATEGORY ---
    fun onShowAddCategoryDialog(show: Boolean) {
        _uiState.update {
            it.copy(
                showAddCategoryDialog = show,
                newCategoryName = "",
                addCategoryError = null,
                successMessage = null
            )
        }
    }

    fun onNewCategoryNameChanged(name: String) {
        _uiState.update { it.copy(newCategoryName = name, addCategoryError = null) }
    }

    fun addCategory() {
        val name = _uiState.value.newCategoryName.trim()
        if (name.isBlank()) {
            _uiState.update { it.copy(addCategoryError = UiText.DynamicString("Nazwa kategorii nie może być pusta")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isAddingCategory = true, addCategoryError = null) }
            when (val result = wordRepository.addCategory(name)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isAddingCategory = false,
                            showAddCategoryDialog = false,
                            newCategoryName = "",
                            successMessage = UiText.DynamicString("Kategoria '${result.data.name}' została pomyślnie dodana")
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isAddingCategory = false,
                            addCategoryError = result.error.asUiText()
                        )
                    }
                }
            }
        }
    }

    // --- EDIT / DELETE CATEGORY ---
    fun onSelectCategoryForEdit(category: UserCategory?) {
        _uiState.update {
            it.copy(
                selectedCategoryForEdit = category,
                editCategoryName = category?.name.orEmpty(),
                editCategoryError = null,
                successMessage = null
            )
        }
    }

    fun onEditCategoryNameChanged(name: String) {
        _uiState.update { it.copy(editCategoryName = name, editCategoryError = null) }
    }

    fun updateCategory() {
        val category = _uiState.value.selectedCategoryForEdit ?: return
        val newName = _uiState.value.editCategoryName.trim()
        if (newName.isBlank()) {
            _uiState.update { it.copy(editCategoryError = UiText.DynamicString("Nazwa kategorii nie może być pusta")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingCategory = true, editCategoryError = null) }
            when (val result = wordRepository.updateCategory(category.id, newName)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isUpdatingCategory = false,
                            selectedCategoryForEdit = null,
                            successMessage = UiText.DynamicString("Kategoria została zaktualizowana")
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isUpdatingCategory = false,
                            editCategoryError = result.error.asUiText()
                        )
                    }
                }
            }
        }
    }

    fun deleteCategory() {
        val category = _uiState.value.selectedCategoryForEdit ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeletingCategory = true, editCategoryError = null) }
            when (val result = wordRepository.deleteCategory(category.id)) {
                is Result.Success -> {
                    val refreshError = when (val refreshResult = refreshWordsUseCase()) {
                        is Result.Success -> null
                        is Result.Error -> refreshResult.error.asUiText()
                    }
                    _uiState.update {
                        it.copy(
                            isDeletingCategory = false,
                            selectedCategoryForEdit = null,
                            successMessage = UiText.DynamicString("Kategoria została usunięta"),
                            error = refreshError
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isDeletingCategory = false,
                            editCategoryError = result.error.asUiText()
                        )
                    }
                }
            }
        }
    }
}
