package pl.cincior.englishreminder.feature.words.presentation.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import pl.cincior.englishreminder.core.presentation.components.AppTextField
import pl.cincior.englishreminder.core.presentation.components.ErrorCard
import pl.cincior.englishreminder.core.presentation.components.LoadingButton
import pl.cincior.englishreminder.core.presentation.components.SuccessCard
import pl.cincior.englishreminder.feature.words.domain.model.UserCategory

@Composable
fun CategoryListRoute(
    onNavigateBack: () -> Unit,
    viewModel: CategoryListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    CategoryListScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onRefresh = viewModel::refreshCategories,
        onShowAddCategoryDialog = viewModel::onShowAddCategoryDialog,
        onNewCategoryNameChange = viewModel::onNewCategoryNameChanged,
        onAddCategoryClick = viewModel::addCategory,
        onSelectCategoryForEdit = viewModel::onSelectCategoryForEdit,
        onEditCategoryNameChange = viewModel::onEditCategoryNameChanged,
        onUpdateCategoryClick = viewModel::updateCategory,
        onDeleteCategoryClick = viewModel::deleteCategory
    )
}

@Composable
private fun CategoryCard(
    category: UserCategory,
    onSelectCategoryForEdit: (UserCategory?) -> Unit
) {
    Card(
        onClick = { if (!category.isDefault) onSelectCategoryForEdit(category) },
        modifier = Modifier.fillMaxWidth(),
        enabled = !category.isDefault,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = category.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (category.isDefault) "Domyślna" else "Edytuj / Usuń ›",
                style = MaterialTheme.typography.bodySmall,
                color = if (category.isDefault) {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryListScreen(
    uiState: CategoryListUiState,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit,
    onShowAddCategoryDialog: (Boolean) -> Unit,
    onNewCategoryNameChange: (String) -> Unit,
    onAddCategoryClick: () -> Unit,
    onSelectCategoryForEdit: (UserCategory?) -> Unit,
    onEditCategoryNameChange: (String) -> Unit,
    onUpdateCategoryClick: () -> Unit,
    onDeleteCategoryClick: () -> Unit
) {
    var showDefaultCategories by rememberSaveable { mutableStateOf(false) }
    val userCategories = uiState.categories.filterNot { it.isDefault }
    val defaultCategories = uiState.categories.filter { it.isDefault }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Kategorie",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onShowAddCategoryDialog(true) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.error != null) {
                    ErrorCard(error = uiState.error)
                }

                if (uiState.successMessage != null) {
                    SuccessCard(message = uiState.successMessage)
                }

                if (uiState.isLoading && uiState.categories.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    if (userCategories.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text(
                                text = "Nie masz jeszcze własnych kategorii. Dodaj pierwszą przyciskiem +.",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (userCategories.isNotEmpty()) {
                        Text(
                            text = "Twoje kategorie",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        userCategories.forEach { category ->
                            CategoryCard(category, onSelectCategoryForEdit)
                        }
                    }

                    if (defaultCategories.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showDefaultCategories = !showDefaultCategories },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(
                                if (showDefaultCategories) {
                                    "Ukryj kategorie domyślne"
                                } else {
                                    "Pokaż kategorie domyślne (${defaultCategories.size})"
                                }
                            )
                        }

                        if (showDefaultCategories) {
                            Text(
                                text = "Kategorie domyślne",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            defaultCategories.forEach { category ->
                                CategoryCard(category, onSelectCategoryForEdit)
                            }
                        }
                    }
                }
            }
        }

        // Dialog Dodawania Katergorii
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

                        if (uiState.addCategoryError != null) {
                            ErrorCard(error = uiState.addCategoryError)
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

        // Dialog Edycji/Usunięcia Katergorii
        if (uiState.selectedCategoryForEdit != null) {
            AlertDialog(
                onDismissRequest = { onSelectCategoryForEdit(null) },
                title = {
                    Text(text = "Zarządzaj kategorią", fontWeight = FontWeight.Bold)
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppTextField(
                            value = uiState.editCategoryName,
                            onValueChange = onEditCategoryNameChange,
                            label = "Nazwa kategorii"
                        )

                        if (uiState.editCategoryError != null) {
                            ErrorCard(error = uiState.editCategoryError)
                        }
                    }
                },
                confirmButton = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LoadingButton(
                            text = "Usuń",
                            onClick = onDeleteCategoryClick,
                            modifier = Modifier.weight(1f),
                            isLoading = uiState.isDeletingCategory,
                            enabled = !uiState.isUpdatingCategory,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            loadingIndicatorColor = MaterialTheme.colorScheme.onError
                        )

                        LoadingButton(
                            text = "Zapisz",
                            onClick = onUpdateCategoryClick,
                            modifier = Modifier.weight(1f),
                            isLoading = uiState.isUpdatingCategory,
                            enabled = !uiState.isDeletingCategory
                        )
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { onSelectCategoryForEdit(null) }) {
                        Text("Anuluj")
                    }
                }
            )
        }
    }
}
