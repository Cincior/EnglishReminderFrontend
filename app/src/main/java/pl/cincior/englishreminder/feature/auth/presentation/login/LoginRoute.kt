package pl.cincior.englishreminder.feature.auth.presentation.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
fun LoginRoute(
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    onVerifyAccountClick: (String) -> Unit,
    onForgotPasswordClick: (email: String) -> Unit,
    startupError: String = "",
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(startupError) {
        viewModel.showStartupError(startupError)
    }

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) {
            onLoginSuccess()
        }
    }

    LoginScreen(
        uiState = uiState,
        onRegisterClick = onRegisterClick,
        onVerifyAccountClick = { onVerifyAccountClick(uiState.email) },
        onForgotPasswordClick = { onForgotPasswordClick(uiState.email) },
        onEmailChange = viewModel::onEmailChanged,
        onPasswordChange = viewModel::onPasswordChanged,
        onRememberMeChange = viewModel::onRememberMeChanged,
        onLoginClick = viewModel::onLoginClick
    )
}

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onRegisterClick: () -> Unit,
    onVerifyAccountClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onLoginClick: () -> Unit
) {
    AuthScreenLayout(
        title = "Zaloguj się",
        description = "Wpisz swoje dane, aby zacząć naukę"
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
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = "Hasło",
            isPassword = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            )
        )

        if (uiState.rememberMeLoaded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = uiState.rememberMe,
                    onCheckedChange = onRememberMeChange,
                    enabled = !uiState.isLoading
                )
                Text(
                    text = "Zapamiętaj mnie",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        } else {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = onForgotPasswordClick,
                enabled = !uiState.isLoading
            ) {
                Text(
                    text = "Nie pamiętasz hasła?",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (uiState.error != null) {
            ErrorCard(error = uiState.error)
        }

        LoadingButton(
            text = "Zaloguj się",
            onClick = onLoginClick,
            isLoading = uiState.isLoading
        )

        TextButton(
            onClick = onRegisterClick,
            enabled = !uiState.isLoading
        ) {
            Text(
                text = "Nie masz konta? Zarejestruj się",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        TextButton(
            onClick = onVerifyAccountClick,
                enabled = !uiState.isLoading
            ) {
                Text(
                    text = "Masz kod weryfikacyjny? Zweryfikuj konto",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
        }
    }
}
