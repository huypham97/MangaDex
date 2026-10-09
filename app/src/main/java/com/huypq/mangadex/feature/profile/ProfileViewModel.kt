package com.huypq.mangadex.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huypq.mangadex.core.common.AppResult
import com.huypq.mangadex.core.designsystem.toErrorText
import com.huypq.mangadex.domain.model.AuthState
import com.huypq.mangadex.domain.repository.AuthRepository
import com.huypq.mangadex.domain.usecase.auth.LogoutUseCase
import com.huypq.mangadex.domain.usecase.profile.LoadProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Loads the signed-in user's profile and handles sign-out.
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val loadProfile: LoadProfileUseCase,
    private val logout: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())

    /** State of the profile tab, observed by the screen. */
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    /** In-flight profile request, cancelled when a newer one starts. */
    private var loadJob: Job? = null

    init {
        // Keep the account in step with the session: load it on sign-in, clear it on sign-out.
        viewModelScope.launch {
            authRepository.authState.collect(::onAuthStateChanged)
        }
    }

    /** Reflects session changes: load the profile on sign-in and clear it on sign-out. */
    private fun onAuthStateChanged(state: AuthState) {
        when (state) {
            is AuthState.LoggedIn -> {
                val user = state.user
                if (user != null) {
                    _uiState.update {
                        it.copy(username = user.username, isLoading = false, error = null)
                    }
                } else {
                    refreshProfile(force = false)
                }
            }

            AuthState.Initializing,
            AuthState.LoggedOut,
                -> {
                // No session: drop the stale account so the sign-in prompt shows a clean screen.
                if (_uiState.value != ProfileUiState()) {
                    _uiState.value = ProfileUiState()
                }
            }
        }
    }

    /**
     * Loads the profile, unless a request is already running.
     *
     * This never retries on a rejected token: a 401 expires the session, and the tab then renders
     * the sign-in prompt instead of looping.
     *
     * @param force `true` for the retry action, which must re-issue the request even though the
     *   previous one already finished.
     */
    private fun refreshProfile(force: Boolean) {
        if (_uiState.value.isLoading && !force) return

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = loadProfile()) {
                is AppResult.Success -> _uiState.update {
                    it.copy(username = result.data.username, isLoading = false, error = null)
                }

                is AppResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, error = result.error.toErrorText())
                }
            }
        }
    }

    /** Retries the profile request, even if the previous one just failed. */
    fun onRetry() {
        refreshProfile(force = true)
    }

    /** Opens the sign-out confirmation dialog. */
    fun onLogoutRequested() {
        _uiState.update { it.copy(isLogoutDialogVisible = true) }
    }

    /** Closes the sign-out dialog without signing out. */
    fun onLogoutDismissed() {
        _uiState.update { it.copy(isLogoutDialogVisible = false) }
    }

    /** Signs the user out once the confirmation dialog is accepted. */
    fun onLogoutConfirmed() {
        if (_uiState.value.isLoggingOut) return

        _uiState.update { it.copy(isLogoutDialogVisible = false, isLoggingOut = true) }
        viewModelScope.launch {
            logout()
        }
    }
}