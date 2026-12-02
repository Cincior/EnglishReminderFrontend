package pl.cincior.englishreminder.feature.words.presentation.home

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import pl.cincior.englishreminder.core.presentation.components.AppTextField
import pl.cincior.englishreminder.core.presentation.components.ErrorCard
import pl.cincior.englishreminder.core.presentation.components.LoadingButton
import pl.cincior.englishreminder.core.presentation.components.SuccessCard
import pl.cincior.englishreminder.core.presentation.components.WordListItem
import pl.cincior.englishreminder.core.presentation.icons.AppIcons

@Composable
fun HomeRoute(
    onNavigateToLogin: () -> Unit,
    onNavigateToWordDetails: (String) -> Unit,
    onNavigationToWordList: () -> Unit,
    onNavigationToAddWord: () -> Unit,
    onNavigateToAttentionWords: () -> Unit,
    onNavigateToCategoryList: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    HomeScreen(
        onNavigateToLogin = {
            viewModel.logout()
            onNavigateToLogin()
        },
        onNavigateToWordDetails = onNavigateToWordDetails,
        onNavigationToWordList = onNavigationToWordList,
        onRefresh = { viewModel.refreshWordsFromBackend() },
        onNavigationToAddWord = onNavigationToAddWord,
        onNavigateToAttentionWords = onNavigateToAttentionWords,
        onNavigateToCategoryList = onNavigateToCategoryList,
        onShowAddCategoryDialog = viewModel::onShowAddCategoryDialog,
        onNewCategoryNameChange = viewModel::onNewCategoryNameChanged,
        onAddCategoryClick = viewModel::addCategory,
        uiState = uiState
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToWordDetails: (String) -> Unit,
    onNavigationToWordList: () -> Unit,
    onNavigationToAddWord: () -> Unit,
    onNavigateToAttentionWords: () -> Unit,
    onNavigateToCategoryList: () -> Unit,
    onShowAddCategoryDialog: (Boolean) -> Unit,
    onNewCategoryNameChange: (String) -> Unit,
    onAddCategoryClick: () -> Unit,
    onRefresh: () -> Unit,
    uiState: HomeUiState
) {
    val todayDate = LocalDate.now(ZoneId.of("Europe/Warsaw"))
    val testedTodayCount = uiState.userWords.filter { word ->
        try {
            Instant.parse(word.insertDateTime)
                .atZone(ZoneId.of("Europe/Warsaw"))
                .toLocalDate() == todayDate
        } catch (_: Exception) {
            false
        }
    }.size

    val welcomeTitle = if (uiState.nickName.isNotBlank()) "Witaj, ${uiState.nickName}!" else "Witaj!"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "English Reminder",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                actions = {
                    TextButton(
                        onClick = onNavigateToLogin,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Wyloguj",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (uiState.error != null) {
                    ErrorCard(error = uiState.error)
                }

                if (uiState.categorySuccessMessage != null) {
                    SuccessCard(message = uiState.categorySuccessMessage)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = welcomeTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Dzisiaj dodanych słówek: $testedTodayCount",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeQuickActionCard(
                            modifier = Modifier.weight(1f),
                            title = "Wyświetl słówka",
                            subtitle = "Zobacz wszystkie",
                            icon = AppIcons.List,
                            isPrimary = true,
                            onClick = onNavigationToWordList
                        )
                        HomeQuickActionCard(
                            modifier = Modifier.weight(1f),
                            title = "Dodaj słówko",
                            subtitle = "Stwórz nowe słówko",
                            icon = AppIcons.Add,
                            isPrimary = false,
                            onClick = onNavigationToAddWord
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeQuickActionCard(
                            modifier = Modifier.weight(1f),
                            title = "Wymagające uwagi",
                            subtitle = "Trudne do zapamiętania",
                            icon = AppIcons.Warning,
                            isPrimary = false,
                            onClick = onNavigateToAttentionWords
                        )
                        HomeQuickActionCard(
                            modifier = Modifier.weight(1f),
                            title = "Kategorie",
                            subtitle = "Zarządzaj kategoriami",
                            icon = AppIcons.Category,
                            isPrimary = false,
                            onClick = onNavigateToCategoryList
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ostatnio dodane słówka",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    if (uiState.isLoading && uiState.userWords.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else if (uiState.userWords.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Brak słówek do wyświetlenia",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            uiState.userWords.sortedByDescending { it.insertDateTime }.take(3).forEach { word ->
                                WordListItem(
                                    wordId = word.id,
                                    word = word.word,
                                    translation = word.translation,
                                    memorizeChance = word.memorizeChance,
                                    category = word.category,
                                    onNavigateToWordDetails = onNavigateToWordDetails
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showAddCategoryDialog) {
            AlertDialog(
                onDismissRequest = { onShowAddCategoryDialog(false) },
                title = {
                    Text(text = "Dodaj nową kategorię", fontWeight = FontWeight.Bold)
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppTextField(
                            value = uiState.newCategoryName,
                            onValueChange = onNewCategoryNameChange,
                            label = "Nazwa kategorii"
                        )

                        if (uiState.categoryError != null) {
                            ErrorCard(error = uiState.categoryError)
                        }
                    }
                },
                confirmButton = {
                    LoadingButton(
                        text = "Dodaj",
                        onClick = onAddCategoryClick,
                        isLoading = uiState.isAddingCategory
                    )
                },
                dismissButton = {
                    TextButton(onClick = { onShowAddCategoryDialog(false) }) {
                        Text("Anuluj")
                    }
                }
            )
        }
    }
}

@Composable
private fun HomeQuickActionCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    isPrimary: Boolean = false,
    onClick: () -> Unit
) {
    val containerColor = if (isPrimary) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }

    val contentColor = if (isPrimary) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val subtitleColor = if (isPrimary) {
        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val iconContainerColor = if (isPrimary) {
        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    }

    val iconTint = if (isPrimary) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.primary
    }

    val border = if (isPrimary) {
        null
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    }

    Card(
        onClick = onClick,
        modifier = modifier.height(124.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = border,
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isPrimary) 2.dp else 0.dp,
            pressedElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
