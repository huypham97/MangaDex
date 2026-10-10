package com.waka.comic.feature.auth.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.UiState
import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.SessionManager
import com.waka.comic.feature.auth.domain.usecase.GetProfileUseCase
import com.waka.comic.feature.auth.domain.usecase.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel màn Cá nhân. Theo dõi `authState`: mỗi lần chuyển sang LoggedIn thì tải lại profile,
 * mỗi lần LoggedOut thì xoá sạch state → đăng nhập tài khoản khác không thấy dữ liệu cũ
 * (ViewModel sống lâu hơn composition của tab).
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val getProfile: GetProfileUseCase,
    private val logout: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.authState
                .map { it is AuthState.LoggedIn }
                .distinctUntilChanged()
                .collect { loggedIn ->
                    if (loggedIn) loadProfile() else _uiState.value = ProfileUiState()
                }
        }
    }

    fun onRetry() {
        viewModelScope.launch { loadProfile() }
    }

    fun onLogoutClick() {
        _uiState.update { it.copy(isLogoutDialogVisible = true) }
    }

    fun onDismissLogoutDialog() {
        if (_uiState.value.isLoggingOut) return
        _uiState.update { it.copy(isLogoutDialogVisible = false) }
    }

    fun onConfirmLogout() {
        if (_uiState.value.isLoggingOut) return // double-tap
        _uiState.update { it.copy(isLoggingOut = true) }
        viewModelScope.launch {
            // Luôn thành công ở mức local (D8). Khi LoggedOut, AuthGate chuyển tab Cá nhân sang
            // màn Yêu cầu đăng nhập (R7) và collector ở init reset state.
            logout()
            _uiState.update { it.copy(isLoggingOut = false, isLogoutDialogVisible = false) }
        }
    }

    private suspend fun loadProfile() {
        _uiState.update { it.copy(profile = UiState.Loading) }
        val result = getProfile()
        _uiState.update {
            it.copy(
                profile = when (result) {
                    is Resource.Success -> UiState.Content(result.data)
                    is Resource.Error -> UiState.Error(result.error)
                },
            )
        }
    }
}
