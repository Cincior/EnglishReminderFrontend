package pl.cincior.englishreminder.feature.auth.presentation.verify

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import pl.cincior.englishreminder.core.presentation.components.AuthScreenLayout
import pl.cincior.englishreminder.core.presentation.components.AppTextField
import pl.cincior.englishreminder.core.presentation.components.ErrorCard
import pl.cincior.englishreminder.core.presentation.components.LoadingButton

@Composable
fun VerifyAccountRoute(
    onBackClicked: () -> Unit,
    onVerifySuccess: () -> Unit,
    viewModel: VerifyAccountViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isVerified) {
        if (uiState.isVerified) {
            onVerifySuccess()
        }
    }

    VerifyAccountScreen(
        uiState = uiState,
        onBackClicked = onBackClicked,
        onEmailChange = viewModel::onEmailChanged,
        onCodeChange = viewModel::onCodeChanged,
        onVerifyClick = viewModel::verifyAccount
    )
}

@Composable
fun VerifyAccountScreen(
    uiState: VerifyAccountUiState,
    onBackClicked: () -> Unit,
    onEmailChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onVerifyClick: () -> Unit
) {
    AuthScreenLayout(
        title = "Weryfikacja konta",
        description = "Wpisz adres e-mail oraz kod weryfikacyjny z wiadomości e-mail"
    ) {
        AppTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = "Adres email",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
        )

        AppTextField(
            value = uiState.code,
            onValueChange = onCodeChange,
            label = "Kod weryfikacyjny",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            )
        )

        if (uiState.error != null) {
            ErrorCard(error = uiState.error)
        }

        LoadingButton(
            text = "Zweryfikuj konto",
            onClick = onVerifyClick,
            isLoading = uiState.isLoading
        )

        OutlinedButton(
            onClick = onBackClicked,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = "Wróć do logowania",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
