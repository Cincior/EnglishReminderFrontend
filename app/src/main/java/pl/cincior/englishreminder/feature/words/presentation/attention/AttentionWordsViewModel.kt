package pl.cincior.englishreminder.feature.words.presentation.attention

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.cincior.englishreminder.core.domain.model.Result
import pl.cincior.englishreminder.core.presentation.asUiText
import pl.cincior.englishreminder.feature.words.domain.model.UserWord
import pl.cincior.englishreminder.feature.words.domain.repository.WordRepository
import pl.cincior.englishreminder.feature.words.domain.usecase.RefreshWordsUseCase
import javax.inject.Inject

@HiltViewModel
class AttentionWordsViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val refreshWordsUseCase: RefreshWordsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AttentionWordsUiState())
    val uiState: StateFlow<AttentionWordsUiState> = _uiState.asStateFlow()

    init {
        observeWords()
    }

    private fun observeWords() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            wordRepository.getUserWords().collect { result ->
                when (result) {
                    is Result.Success -> {
                        val attentionWords = result.data
                            .filter { word -> word.memorizeChance < 90f && !word.category.isLearned }
                            .sortedWith(compareBy<UserWord> { word -> word.memorizeChance >= 0f }.thenBy { word -> word.memorizeChance })
                            .take(10)
                        _uiState.update {
                            it.copy(
                                words = attentionWords,
                                isLoading = false,
                                error = null
                            )
                        }
                    }
                    is Result.Error -> {
                        _uiState.update {
                            it.copy(
                                words = emptyList(),
                                isLoading = false,
                                error = result.error.asUiText()
                            )
                        }
                    }
                }
            }
        }
    }

    fun refreshWords() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = refreshWordsUseCase()) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.error.asUiText()) }
            }
        }
    }
}
