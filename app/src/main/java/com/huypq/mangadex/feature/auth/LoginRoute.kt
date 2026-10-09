package com.huypq.mangadex.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.collectLatest

/**
 * Stateful wrapper around [LoginScreen]: it connects the view model and navigates away when the
 * sign-in succeeds.
 *
 * @param onLoggedIn called after a successful sign-in.
 * @param onNavigateBack called when the user dismisses the login screen.
 * @param modifier optional layout modifier.
 * @param viewModel the screen's state holder.
 */
@Composable
fun LoginRoute(
    onLoggedIn: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { event ->
            if (event is LoginEvent.Success) {
                onLoggedIn()
            }
        }
    }

    LoginScreen(
        uiState = uiState,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onClearUsername = viewModel::onClearUsername,
        onSubmit = viewModel::onSubmit,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    )
}