package com.waka.comic.feature.auth.presentation.gate

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.waka.comic.core.session.AuthState

/** Test tag cho UI test. */
const val AUTH_GATE_LOADING_TAG = "auth_gate_loading"

/**
 * Cổng đăng nhập dùng chung cho tab Tủ truyện và Cá nhân (PBI-20), và cho mọi màn cần đăng nhập về sau.
 *
 * - [AuthState.Unknown] → [loadingContent] (đang khởi tạo phiên, tránh nhấp nháy nội dung sai).
 * - [AuthState.LoggedOut] → [LoginRequiredScreen]; [loggedInContent] KHÔNG được compose nên không gọi API user-only.
 * - [AuthState.LoggedIn] → [loggedInContent].
 */
@Composable
fun AuthGate(
    authState: AuthState,
    onNavigateToLogin: () -> Unit,
    loadingContent: @Composable () -> Unit = { DefaultGateLoading() },
    loggedInContent: @Composable () -> Unit,
) {
    when (authState) {
        AuthState.Unknown -> loadingContent()
        AuthState.LoggedOut -> LoginRequiredScreen(onNavigateToLogin = onNavigateToLogin)
        is AuthState.LoggedIn -> loggedInContent()
    }
}

@Composable
private fun DefaultGateLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.testTag(AUTH_GATE_LOADING_TAG))
    }
}
