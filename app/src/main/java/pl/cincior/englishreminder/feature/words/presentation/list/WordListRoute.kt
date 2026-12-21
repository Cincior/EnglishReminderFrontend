package pl.cincior.englishreminder.feature.words.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pl.cincior.englishreminder.core.presentation.components.AppDropdownMenu
import pl.cincior.englishreminder.core.presentation.components.ErrorCard
import pl.cincior.englishreminder.core.presentation.components.WordListItem
import pl.cincior.englishreminder.feature.words.domain.model.UserWord
import pl.cincior.englishreminder.feature.words.domain.model.UserCategory

private enum class MemorizeChanceSort {
    NONE,
    ASCENDING,
    DESCENDING
}

@Composable
fun WordListRoute(
    onNavigateToWordDetails: (String) -> Unit,
    onNavigateToCategoryTest: (UserCategory) -> Unit,
    onBackClick: () -> Unit,
    viewModel: WordListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.refreshWordsFromBackend()
    }

    WordListScreen(
        uiState = uiState,
        onWordClick = onNavigateToWordDetails,
        onCategoryTestClick = onNavigateToCategoryTest,
        onBackClick = onBackClick,
        onRefresh = {
            viewModel.refreshWordsFromBackend(isRefreshTriggered = true)
        },
        onCategoryChange = { category -> viewModel.onCategoryChange(category) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordListScreen(
    uiState: WordListUiState,
    onWordClick: (String) -> Unit,
    onCategoryTestClick: (UserCategory) -> Unit,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onCategoryChange: (UserCategory?) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var chanceSortOrder by rememberSaveable { mutableStateOf(MemorizeChanceSort.NONE) }
    var visibleWords by remember { mutableStateOf(uiState.wordList) }
    var isFiltering by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.wordList, searchQuery, uiState.category, chanceSortOrder) {
        isFiltering = true
        visibleWords = withContext(Dispatchers.Default) {
            var currentWords = uiState.wordList

            if (uiState.category != null) {
                currentWords = currentWords.filter { word ->
                    word.category.id == uiState.category.id
                }
            }

            if (searchQuery.isNotBlank()) {
                currentWords = currentWords.filter { word ->
                    word.word.contains(searchQuery, ignoreCase = true) ||
                            word.translation.contains(searchQuery, ignoreCase = true)
                }
            }

            when (chanceSortOrder) {
                MemorizeChanceSort.NONE -> currentWords
                MemorizeChanceSort.ASCENDING -> currentWords.sortedWith(
                    compareBy<UserWord> { it.memorizeChance < 0f }
                        .thenBy { it.memorizeChance }
                )
                MemorizeChanceSort.DESCENDING -> currentWords.sortedWith(
                    compareBy<UserWord> { it.memorizeChance < 0f }
                        .thenByDescending { it.memorizeChance }
                )
            }
        }
        isFiltering = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Lista słówek",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${uiState.wordList.size} słówek w bazie",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text(
                            text = "←",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshTriggered,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Szukaj słówka...") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Text("×", style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppDropdownMenu(
                        options = uiState.categories,
                        selectedOption = uiState.category,
                        onOptionSelected = onCategoryChange,
                        optionLabel = { it.displayName },
                        label = "Kategoria",
                        placeholder = "Wszystkie",
                        clearOptionLabel = "Wszystkie kategorie",
                        modifier = Modifier.weight(1f),
                        groupLabel = { it.groupName }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AppDropdownMenu(
                        options = listOf(
                            MemorizeChanceSort.ASCENDING,
                            MemorizeChanceSort.DESCENDING
                        ),
                        selectedOption = chanceSortOrder.takeUnless {
                            it == MemorizeChanceSort.NONE
                        },
                        onOptionSelected = { chanceSortOrder = it ?: MemorizeChanceSort.NONE },
                        optionLabel = {
                            when (it) {
                                MemorizeChanceSort.NONE -> "Domyślna kolejność"
                                MemorizeChanceSort.ASCENDING -> "Rosnąco"
                                MemorizeChanceSort.DESCENDING -> "Malejąco"
                            }
                        },
                        label = "Szansa",
                        placeholder = "Domyślna",
                        clearOptionLabel = "Domyślna kolejność",
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = "${visibleWords.size} z ${uiState.wordList.size}",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End
                )

                uiState.category?.let { category ->
                    val categoryWordCount = uiState.wordList.count { it.category.id == category.id }
                    Button(
                        onClick = { onCategoryTestClick(category) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        enabled = categoryWordCount > 0
                    ) {
                        Text("Rozpocznij test ($categoryWordCount)")
                    }
                }

                if (uiState.error != null) {
                    ErrorCard(
                        error = uiState.error,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                if (visibleWords.isEmpty() && !uiState.isLoading && !isFiltering) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Text(
                                text = when {
                                    searchQuery.isNotBlank() -> "Nie znaleziono słówek pasujących do wyszukiwania"
                                    uiState.category != null -> "Brak słówek w tej kategorii"
                                    else -> "Twoja lista jest jeszcze pusta"
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = visibleWords,
                            key = { word -> word.id }
                        ) { word ->
                            WordListItem(
                                wordId = word.id,
                                word = word.word,
                                translation = word.translation,
                                memorizeChance = word.memorizeChance,
                                category = word.category,
                                onNavigateToWordDetails = onWordClick,
                                animateMemorizeChance = false
                            )
                        }
                    }
                }
            }
        }
    }
}
