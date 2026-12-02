package pl.cincior.englishreminder.feature.auth.presentation.reset_request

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
fun ResetRequestRoute(
    onBackClicked: () -> Unit,
    onRequestSuccess: (email: String) -> Unit,
    viewModel: ResetRequestViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isRequested) {
        if (uiState.isRequested) {
            onRequestSuccess(uiState.email)
        }
    }

    ResetRequestScreen(
        uiState = uiState,
        onBackClicked = onBackClicked,
        onEmailChange = viewModel::onEmailChanged,
        onSendClick = viewModel::sendResetRequest
    )
}

@Composable
fun ResetRequestScreen(
    uiState: ResetRequestUiState,
    onBackClicked: () -> Unit,
    onEmailChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    AuthScreenLayout(
        title = "Resetowanie hasła",
        description = "Wpisz swój adres e-mail, aby otrzymać kod do zresetowania hasła"
    ) {
        AppTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = "Adres email",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            )
        )

        if (uiState.error != null) {
            ErrorCard(error = uiState.error)
        }

        LoadingButton(
            text = "Wyślij kod resetujący",
            onClick = onSendClick,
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
