package pl.cincior.englishreminder.feature.words.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import pl.cincior.englishreminder.core.data.util.TokenClaimsService
import pl.cincior.englishreminder.core.domain.model.Result
import pl.cincior.englishreminder.core.domain.model.error.WordError
import pl.cincior.englishreminder.core.domain.repository.TokenStorage
import pl.cincior.englishreminder.core.presentation.UiText
import pl.cincior.englishreminder.core.presentation.asUiText
import pl.cincior.englishreminder.feature.words.domain.model.UserWord
import pl.cincior.englishreminder.feature.words.domain.repository.WordRepository
import pl.cincior.englishreminder.feature.words.domain.usecase.RefreshWordsUseCase
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val refreshWordsUseCase: RefreshWordsUseCase,
    private val tokenClaimsService: TokenClaimsService,
    private val tokenStorage: TokenStorage
) : ViewModel() {
    private val _uiState: MutableStateFlow<HomeUiState> = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        getNickname()
        subscribeUserWords()
        subscribeUserCategories()
        refreshWordsFromBackend()
    }

    private fun subscribeUserWords() {
        viewModelScope.launch {
            wordRepository.getUserWords().collect { userWords ->
                when (userWords) {
                    is Result.Success -> {
                        val sortedWords = userWords.data
                        val attentionWords = sortedWords
                            .filter { word -> word.memorizeChance < 90f }
                            .sortedWith(compareBy<UserWord> { word -> word.memorizeChance >= 0f }.thenBy { word -> word.memorizeChance })
                            .take(10)
                        _uiState.update { it.copy(userWords = sortedWords, attentionWords = attentionWords, error = null) }
                    }
                    is Result.Error -> _uiState.update { it.copy(userWords = emptyList(), attentionWords = emptyList(), error = userWords.error.asUiText()) }
                }
            }
        }
    }

    private fun subscribeUserCategories() {
        viewModelScope.launch {
            wordRepository.getUserCategories().collect { categoriesResult ->
                if (categoriesResult is Result.Success) {
                    _uiState.update { it.copy(categories = categoriesResult.data) }
                }
            }
        }
    }

    fun refreshWordsFromBackend() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = withTimeoutOrNull(10_000L.milliseconds) {
                refreshWordsUseCase()
            }

            if (result == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = WordError.Network.NETWORK_ERROR.asUiText()
                    )
                }
            } else {
                when (result) {
                    is Result.Success -> _uiState.update { it.copy(isLoading = false) }
                    is Result.Error -> _uiState.update { it.copy(error = result.error.asUiText(), isLoading = false) }
                }
            }
        }
    }

    fun onShowAddCategoryDialog(show: Boolean) {
        _uiState.update {
            it.copy(
                showAddCategoryDialog = show,
                newCategoryName = "",
                categoryError = null,
                categorySuccessMessage = null
            )
        }
    }

    fun onNewCategoryNameChanged(name: String) {
        _uiState.update {
            it.copy(
                newCategoryName = name,
                categoryError = null
            )
        }
    }

    fun addCategory() {
        val categoryName = _uiState.value.newCategoryName.trim()
        if (categoryName.isBlank()) {
            _uiState.update { it.copy(categoryError = UiText.DynamicString("Nazwa kategorii nie może być pusta")) }
            return
        }

        val existingUserCategory = _uiState.value.categories.any { cat ->
            cat.name.equals(categoryName, ignoreCase = true)
        }
        if (existingUserCategory) {
            _uiState.update { it.copy(categoryError = UiText.DynamicString("Kategoria o tej nazwie już istnieje")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isAddingCategory = true, categoryError = null) }
            when (val result = wordRepository.addCategory(categoryName)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isAddingCategory = false,
                            showAddCategoryDialog = false,
                            newCategoryName = "",
                            categorySuccessMessage = UiText.DynamicString("Kategoria '${result.data.name}' została pomyślnie dodana!")
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isAddingCategory = false,
                            categoryError = result.error.asUiText()
                        )
                    }
                }
            }
        }
    }

    fun getNickname() {
        viewModelScope.launch {
            val claims = tokenClaimsService.getUserClaims()
            val name = claims?.nickname.orEmpty()
            _uiState.update { it.copy(nickName = name) }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenStorage.clearAuthToken()
            tokenStorage.clearRefreshToken()
            tokenStorage.clearRememberMe()
            _uiState.update { it.copy(isLoggedIn = false) }
        }
    }
}
