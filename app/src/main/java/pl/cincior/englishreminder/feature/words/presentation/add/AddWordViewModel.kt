package pl.cincior.englishreminder.feature.words.presentation.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.cincior.englishreminder.R
import pl.cincior.englishreminder.core.domain.model.Result
import pl.cincior.englishreminder.core.presentation.UiText
import pl.cincior.englishreminder.core.presentation.asUiText
import pl.cincior.englishreminder.feature.words.domain.model.UserCategory
import pl.cincior.englishreminder.feature.words.domain.repository.WordRepository
import pl.cincior.englishreminder.feature.words.domain.usecase.AddWordParams
import pl.cincior.englishreminder.feature.words.domain.usecase.AddWordUseCase
import javax.inject.Inject

@HiltViewModel
class AddWordViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val addWordUseCase: AddWordUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddWordUiState())
    val uiState: StateFlow<AddWordUiState> = _uiState.asStateFlow()


    init {
        viewModelScope.launch {
            wordRepository.getUserCategories().collect { result ->
                when (result) {
                    is Result.Success -> _uiState.update { state ->
                        val defaultCategory = result.data.firstOrNull { cat ->
                            cat.name.trim().uppercase().replace(' ', '_').replace('-', '_') == "NOT_LEARNED" || cat.displayName == "Nienauczone"
                        } ?: result.data.firstOrNull()
                        val selectedCategory = state.selectedCategory
                            ?.let { selected -> result.data.firstOrNull { it.id == selected.id } }
                            ?: defaultCategory
                        state.copy(categories = result.data, selectedCategory = selectedCategory)
                    }
                    is Result.Error -> _uiState.update { it.copy(error = result.error.asUiText()) }
                }
            }
        }
        viewModelScope.launch {
            when (val result = wordRepository.fetchUserCategories()) {
                is Result.Success -> Unit
                is Result.Error -> _uiState.update { it.copy(error = result.error.asUiText()) }
            }
        }
    }

    fun onWordChanged(newWord: String) {
        _uiState.update { it.copy(word = newWord, error = null) }
    }

    fun onTranslationChanged(newTranslation: String) {
        _uiState.update { it.copy(translation = newTranslation, error = null) }
    }

    fun onForceDuplicateChanged(force: Boolean) {
        _uiState.update { it.copy(forceDuplicate = force) }
    }

    fun onCategorySelected(category: UserCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onScheduleNotificationChanged(schedule: Boolean) {
        _uiState.update { it.copy(scheduleNotification = schedule) }
    }

    fun onScheduleTimeChanged(hour: Int, minute: Int) {
        _uiState.update { it.copy(scheduleDateTime = it.scheduleDateTime.copy(hour = hour, minute = minute)) }
    }

    fun onScheduleDateChanged(dateMilis: Long?) {
        if (dateMilis == null) {
            return
        }
        _uiState.update { it.copy(scheduleDateTime = it.scheduleDateTime.copy(date = dateMilis)) }
    }

    fun addWord() {
        val currentState = _uiState.value
        val selectedCategory = currentState.selectedCategory
        if (selectedCategory == null) {
            _uiState.update { it.copy(error = UiText.DynamicString("Brak dostępnych kategorii")) }
            return
        }
        if (currentState.word.isBlank() || currentState.translation.isBlank()) {
            _uiState.update {
                it.copy(error = UiText.StringResource(R.string.error_fill_word_and_translation))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val addResult = addWordUseCase(
                AddWordParams(
                    word = currentState.word.trim(),
                    translation = currentState.translation.trim(),
                    forceDuplicate = currentState.forceDuplicate,
                    categoryId = selectedCategory.id,
                    scheduleNotification = currentState.scheduleNotification,
                    scheduleTimeIso = if (currentState.scheduleNotification) currentState.scheduleDateTime.toISOString() else null
                )
            )

            when (addResult) {
                is Result.Success -> {
                    val wordData = addResult.data
                    if (wordData.created) {
                        if (wordData.notificationFailed) {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isWordAdded = true,
                                    isNotificationCreated = false,
                                    error = UiText.DynamicString("Słówko zostało pomyślnie dodane, ale nie udało się zaplanować powiadomienia.")
                                )
                            }
                        } else {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = null,
                                    isWordAdded = true,
                                    isNotificationCreated = true
                                )
                            }
                        }
                    } else if (wordData.existingWordId != null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = UiText.StringResource(R.string.error_word_exists)
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, error = UiText.StringResource(R.string.error_failed_to_add_word)) }
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = addResult.error.asUiText()) }
                }
            }
        }
    }
}
