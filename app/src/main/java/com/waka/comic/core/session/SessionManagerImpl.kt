package com.waka.comic.core.session

import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.Resource
import com.waka.comic.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

/**
 * Cài đặt [SessionManager].
 *
 * Lưu ý kiến trúc: lớp này nằm ở `core/session` (theo yêu cầu cấu trúc thư mục) nhưng phụ thuộc
 * *interface* [AuthRepository] của `feature/auth/domain` (pure Kotlin, không kéo theo Android).
 * [CẦN CHỐT: nếu muốn `core` hoàn toàn độc lập `feature`, chuyển SessionManager vào `feature/auth`.]
 */
@Singleton
class SessionManagerImpl @Inject constructor(
    private val sessionStorage: SessionStorage,
    private val sessionCleaner: SessionCleaner,
    private val authRepository: AuthRepository,
) : SessionManager {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unknown)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _authEvents = MutableSharedFlow<AuthEvent>(extraBufferCapacity = 1)
    override val authEvents: SharedFlow<AuthEvent> = _authEvents.asSharedFlow()

    private val initialized = AtomicBoolean(false)

    override suspend fun init() {
        if (!initialized.compareAndSet(false, true)) return // D13
        try {
            runInit()
        } catch (e: CancellationException) {
            initialized.set(false) // bị huỷ giữa chừng: cho phép init lại, tránh kẹt ở Unknown
            throw e
        }
    }

    private suspend fun runInit() {
        try {
            sessionStorage.loadFromDisk()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // đọc đĩa lỗi → coi như chưa đăng nhập
        }

        if (sessionStorage.getTokens() == null) {
            _authState.value = AuthState.LoggedOut
            return
        }

        // Có token: xác nhận bằng /user/me. Access token hết hạn (15 phút) thì TokenAuthenticator tự refresh rồi retry.
        when (val me = authRepository.getMe()) {
            is Resource.Success -> _authState.value = AuthState.LoggedIn(me.data.id)
            is Resource.Error ->
                // 401 sau khi đã thử refresh → phiên chết (nếu Authenticator đã expire thì state đã là LoggedOut).
                // Lỗi mạng/5xx → giữ LoggedIn (D14).
                if (me.error is AppError.Unauthorized) {
                    if (_authState.value != AuthState.LoggedOut) expire()
                } else if (_authState.value != AuthState.LoggedOut) {
                    _authState.value = AuthState.LoggedIn(null)
                }
        }
    }

    override suspend fun login(username: String, password: String): Resource<Unit> {
        val tokens = when (val result = authRepository.login(username, password)) {
            is Resource.Error -> return result
            is Resource.Success -> result.data
        }
        try {
            sessionStorage.saveTokens(tokens)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Resource.Error(AppError.Unknown(e))
        }
        // D12: phát LoggedIn trước; /user/me lỗi không làm mất phiên (userId bổ sung sau qua onUserResolved).
        _authState.value = AuthState.LoggedIn(null)
        fetchUserId()?.let(::onUserResolved)
        return Resource.Success(Unit)
    }

    override suspend fun logout(): Resource<Unit> {
        // D8: chỉ xoá local (token + Room), luôn thành công. Chạy NonCancellable để rời màn giữa chừng vẫn đăng xuất xong.
        withContext(NonCancellable) { clearAndSignOut() }
        return Resource.Success(Unit)
    }

    override suspend fun expire() {
        withContext(NonCancellable) { clearAndSignOut() }
        _authEvents.tryEmit(AuthEvent.SessionExpired)
    }

    override fun currentTokens(): AuthTokens? = sessionStorage.getTokens()

    override fun isLoggedIn(): Boolean = _authState.value is AuthState.LoggedIn

    override fun onUserResolved(userId: String) {
        _authState.update { current ->
            if (current is AuthState.LoggedIn && current.userId == null) AuthState.LoggedIn(userId) else current
        }
    }

    private suspend fun clearAndSignOut() {
        try {
            sessionCleaner.clear()
        } finally {
            _authState.value = AuthState.LoggedOut
        }
    }

    private suspend fun fetchUserId(): String? =
        (authRepository.getMe() as? Resource.Success)?.data?.id
}
