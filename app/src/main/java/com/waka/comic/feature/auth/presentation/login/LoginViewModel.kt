package com.waka.comic.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waka.comic.core.common.Resource
import com.waka.comic.feature.auth.domain.usecase.LoginUseCase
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
 * ViewModel màn Login. Mọi hàm `on*` được gọi từ main thread, nên kiểm tra
 * `isSubmitting` rồi đặt cờ là đủ để chặn double-tap (không cần khoá).
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events: Flow<LoginEvent> = _events.receiveAsFlow()

    fun onUsernameChange(value: String) {
        _uiState.update {
            it.copy(username = value, submitError = null, fieldError = null)
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(password = value, submitError = null, fieldError = null)
        }
    }

    fun onClearUsername() = onUsernameChange("")

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onSubmit() {
        val current = _uiState.value
        if (current.isSubmitting) return // double-tap

        val validation = loginUseCase.validate(current.username, current.password)
        if (!validation.isValid) {
            _uiState.update { it.copy(fieldError = validation.username ?: validation.password) }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, fieldError = null, submitError = null) }
        viewModelScope.launch {
            val result = loginUseCase(current.username, current.password)
            // Mật khẩu chỉ dùng cho một request: xoá khỏi state khi có kết quả (PBI-01: giữ username, xoá password).
            _uiState.update { it.copy(isSubmitting = false, password = "") }
            when (result) {
                is Resource.Success -> _events.send(LoginEvent.Success)
                is Resource.Error -> _uiState.update { it.copy(submitError = result.error) }
            }
        }
    }
}
