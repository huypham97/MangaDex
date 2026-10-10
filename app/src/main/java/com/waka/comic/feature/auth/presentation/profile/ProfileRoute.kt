package com.waka.comic.feature.auth.presentation.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Điểm nối Hilt/ViewModel với [ProfileScreen] (stateless). Chỉ được compose khi Logged In (bọc bởi AuthGate). */
@Composable
fun ProfileRoute(viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileScreen(
        state = state,
        onRetry = viewModel::onRetry,
        onLogoutClick = viewModel::onLogoutClick,
        onConfirmLogout = viewModel::onConfirmLogout,
        onDismissLogoutDialog = viewModel::onDismissLogoutDialog,
    )
}
