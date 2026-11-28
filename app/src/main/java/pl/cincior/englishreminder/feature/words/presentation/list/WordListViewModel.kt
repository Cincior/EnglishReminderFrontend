package pl.cincior.englishreminder.feature.words.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.cincior.englishreminder.core.domain.model.Result
import pl.cincior.englishreminder.core.presentation.asUiText
import pl.cincior.englishreminder.feature.words.domain.model.UserCategory
import pl.cincior.englishreminder.feature.words.domain.repository.WordRepository
import javax.inject.Inject

@HiltViewModel
class WordListViewModel @Inject constructor(
    private val wordRepository: WordRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(WordListUiState())
    val uiState: StateFlow<WordListUiState> = _uiState

    init {
        subscribeUserWords()
        subscribeCategories()
    }

    private fun subscribeUserWords() {
        viewModelScope.launch {
            wordRepository.getUserWords().collect { userWords ->
                when (userWords) {
                    is Result.Success -> _uiState.update { it.copy(wordList = userWords.data, error = null) }
                    is Result.Error -> _uiState.update { it.copy(wordList = emptyList(), error = userWords.error.asUiText()) }
                }
            }
        }
    }

    private fun subscribeCategories() {
        viewModelScope.launch {
            wordRepository.getUserCategories().collect { result ->
                if (result is Result.Success) {
                    _uiState.update { it.copy(categories = result.data) }
                }
            }
        }
    }

    fun refreshWordsFromBackend() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val wordsResult = wordRepository.fetchUserWords()
            val categoriesResult = wordRepository.fetchUserCategories()
            when (wordsResult) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false) }
                is Result.Error -> _uiState.update { it.copy(error = wordsResult.error.asUiText(), isLoading = false) }
            }
            if (categoriesResult is Result.Error && wordsResult is Result.Success) {
                _uiState.update { it.copy(error = categoriesResult.error.asUiText()) }
            }
        }
    }

    fun onCategoryChange(category: UserCategory?) {
        viewModelScope.launch {
            _uiState.update { it.copy(category = category, isCategoryExpanded = false) }
        }
    }

    fun onCategoryDismiss() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCategoryExpanded = false) }
        }
    }

    fun onCategoryExpand() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCategoryExpanded = true) }
        }
    }
}
