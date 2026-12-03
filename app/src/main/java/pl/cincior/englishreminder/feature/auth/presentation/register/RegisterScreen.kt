package pl.cincior.englishreminder.feature.auth.presentation.register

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
fun RegisterRoute(
    onBackClicked: () -> Unit,
    onRegisterSuccess: (String) -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isRegistered) {
        if (uiState.isRegistered) {
            onRegisterSuccess(uiState.email)
        }
    }

    RegisterScreen(
        uiState = uiState,
        onBackClicked = onBackClicked,
        onNameChange = viewModel::onNameChanged,
        onSurnameChange = viewModel::onSurnameChanged,
        onNicknameChange = viewModel::onNicknameChanged,
        onEmailChange = viewModel::onEmailChanged,
        onPasswordChange = viewModel::onPasswordChanged,
        onRegisterClick = viewModel::registerUser
    )
}

@Composable
fun RegisterScreen(
    uiState: RegisterUiState,
    onBackClicked: () -> Unit,
    onNameChange: (String) -> Unit,
    onSurnameChange: (String) -> Unit,
    onNicknameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit
) {
    AuthScreenLayout(
        title = "Stwórz konto",
        description = "Wypełnij formularz, aby dołączyć do English Reminder"
    ) {
        AppTextField(
            value = uiState.name,
            onValueChange = onNameChange,
            label = "Imię",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )

        AppTextField(
            value = uiState.surname,
            onValueChange = onSurnameChange,
            label = "Nazwisko",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )

        AppTextField(
            value = uiState.nickname,
            onValueChange = onNicknameChange,
            label = "Pseudonim",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )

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

        if (uiState.error != null) {
            ErrorCard(error = uiState.error)
        }

        LoadingButton(
            text = "Zarejestruj się",
            onClick = onRegisterClick,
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
                text = "Mam już konto (Wróć)",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
