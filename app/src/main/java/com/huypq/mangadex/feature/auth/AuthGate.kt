package com.huypq.mangadex.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huypq.mangadex.core.designsystem.components.LoadingView
import com.huypq.mangadex.domain.model.AuthState
import com.huypq.mangadex.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/** Exposes the current [AuthState] to [AuthGate]. */
@HiltViewModel
class AuthGateViewModel @Inject constructor(
    authRepository: AuthRepository,
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authState
}

/**
 * Shows [content] only when the user is signed in. While the stored session is being restored it
 * shows a loading view, and when signed out it shows a sign-in prompt instead of the content.
 *
 * @param onLoginRequested called when the user asks to sign in.
 * @param modifier optional layout modifier.
 * @param viewModel supplies the current auth state.
 * @param content the protected screen.
 */
@Composable
fun AuthGate(
    onLoginRequested: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthGateViewModel = hiltViewModel(),
    content: @Composable () -> Unit,
) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    when (authState) {
        AuthState.Initializing -> LoadingView(modifier = modifier)
        is AuthState.LoggedIn -> content()
        AuthState.LoggedOut -> LoginRequiredScreen(
            onLoginRequested = onLoginRequested,
            modifier = modifier,
        )
    }
}
