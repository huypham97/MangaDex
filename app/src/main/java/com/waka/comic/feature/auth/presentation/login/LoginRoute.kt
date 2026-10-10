package com.waka.comic.feature.auth.presentation.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Điểm nối Hilt/ViewModel với [LoginScreen] (stateless).
 * [onLoginSuccess] được gọi một lần khi đăng nhập thành công; AppNavHost dùng nó để pop về
 * tab đã kích hoạt Login (R6).
 */
@Composable
fun LoginRoute(
    onClose: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnLoginSuccess by rememberUpdatedState(onLoginSuccess)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                LoginEvent.Success -> currentOnLoginSuccess()
            }
        }
    }

    LoginScreen(
        state = state,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onClearUsername = viewModel::onClearUsername,
        onSubmit = viewModel::onSubmit,
        onClose = onClose,
    )
}
