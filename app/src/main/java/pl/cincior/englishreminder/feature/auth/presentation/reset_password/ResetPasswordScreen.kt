package pl.cincior.englishreminder.feature.auth.presentation.reset_password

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
fun ResetPasswordRoute(
    onBackClicked: () -> Unit,
    onResetSuccess: () -> Unit,
    viewModel: ResetPasswordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isReset) {
        if (uiState.isReset) {
            onResetSuccess()
        }
    }

    ResetPasswordScreen(
        uiState = uiState,
        onBackClicked = onBackClicked,
        onEmailChange = viewModel::onEmailChanged,
        onCodeChange = viewModel::onCodeChanged,
        onNewPasswordChange = viewModel::onNewPasswordChanged,
        onResetClick = viewModel::resetPassword
    )
}

@Composable
fun ResetPasswordScreen(
    uiState: ResetPasswordUiState,
    onBackClicked: () -> Unit,
    onEmailChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onResetClick: () -> Unit
) {
    AuthScreenLayout(
        title = "Ustaw nowe hasło",
        description = "Wpisz kod z wiadomości e-mail oraz ustaw swoje nowe hasło"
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
            label = "Kod z wiadomości e-mail",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            )
        )

        AppTextField(
            value = uiState.newPassword,
            onValueChange = onNewPasswordChange,
            label = "Nowe hasło",
            isPassword = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            )
        )

        if (uiState.error != null) {
            ErrorCard(error = uiState.error)
        }

        LoadingButton(
            text = "Zmień hasło",
            onClick = onResetClick,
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
