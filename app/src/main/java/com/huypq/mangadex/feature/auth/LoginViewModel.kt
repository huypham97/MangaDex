package com.huypq.mangadex.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huypq.mangadex.R
import com.huypq.mangadex.core.common.AppError
import com.huypq.mangadex.core.common.AppResult
import com.huypq.mangadex.core.designsystem.ErrorText
import com.huypq.mangadex.core.designsystem.toErrorText
import com.huypq.mangadex.domain.usecase.auth.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Drives the login form: validates input, runs [LoginUseCase], and exposes the state to
 * [LoginScreen] plus one-shot [events] to [LoginRoute].
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val login: LoginUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())

    /** State of the form, observed by the screen. */
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<LoginEvent>()

    /** One-shot events, such as a successful sign-in. */
    val events: Flow<LoginEvent> = _events.receiveAsFlow()

    /** Updates the username and clears any previous error. */
    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, error = null) }
    }

    /** Updates the password and clears any previous error. */
    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    /** Flips whether the password is shown in clear text. */
    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    /** Empties the username field. */
    fun onClearUsername() {
        _uiState.update { it.copy(username = "", error = null) }
    }

    /** Validates the form and, when it is valid, attempts to sign in. */
    fun onSubmit() {
        val state = _uiState.value
        if (state.isLoading) return

        val validationError = validate(state)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = login(state.username, state.password)) {
                is AppResult.Success -> {
                    _uiState.value = LoginUiState()
                    _events.trySend(LoginEvent.Success)
                }

                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        // Clear the password only for wrong credentials, so the user can retry.
                        password = if (result.error is AppError.InvalidCredentials) "" else it.password,
                        error = result.error.toErrorText(),
                    )
                }
            }
        }
    }

    /** Returns the first missing-field error, or `null` when the form is complete. */
    private fun validate(state: LoginUiState): ErrorText? = when {
        state.username.isEmpty() -> ErrorText.Res(R.string.login_error_username_required)
        state.password.isEmpty() -> ErrorText.Res(R.string.login_error_password_required)
        else -> null
    }
}