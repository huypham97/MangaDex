package com.waka.comic.feature.detail.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.UiState
import com.waka.comic.core.image.CoverSize
import com.waka.comic.core.image.ImageUrlBuilder
import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.SessionManager
import com.waka.comic.feature.detail.domain.model.MangaDetail
import com.waka.comic.feature.detail.domain.repository.DetailRepository
import com.waka.comic.feature.detail.domain.repository.FollowRepository
import com.waka.comic.feature.detail.presentation.model.MangaDetailUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: DetailRepository,
    private val followRepository: FollowRepository,
    private val sessionManager: SessionManager,
    private val images: ImageUrlBuilder,
) : ViewModel() {

    private val mangaId: String = checkNotNull(savedStateHandle["mangaId"])

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<DetailEvent>(Channel.BUFFERED)
    val events: Flow<DetailEvent> = _events.receiveAsFlow()

    private var authState: AuthState = AuthState.Unknown

    /** Tăng mỗi khi đổi phiên (đăng nhập/đăng xuất/đổi tài khoản): kết quả của phiên cũ bị bỏ (B16-10, B16-11). */
    private var sessionEpoch = 0
    private var followJob: Job? = null

    init {
        retryManga()
        retryStats()
        observeAuthState()
    }

    fun retryManga() {
        viewModelScope.launch {
            _uiState.update { it.copy(mangaState = UiState.Loading) }
            val state = repository.getManga(mangaId).toUiState { it.toUi() }
            _uiState.update { it.copy(mangaState = state) }
        }
    }

    fun retryStats() {
        viewModelScope.launch {
            _uiState.update { it.copy(statsState = UiState.Loading) }
            val state = repository.getStats(mangaId).toUiState { it }
            _uiState.update { it.copy(statsState = state) }
        }
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            sessionManager.authState
                .distinctUntilChanged(::isSameSession)
                .collectLatest { state ->
                    authState = state
                    sessionEpoch++
                    followJob?.cancel()
                    followJob = null
                    when (state) {
                        AuthState.Unknown -> setFollow(FollowUiState.Unavailable)
                        AuthState.LoggedOut -> setFollow(FollowUiState.LoggedOut)
                        is AuthState.LoggedIn -> checkFollowState(sessionEpoch)
                    }
                }
        }
    }

    private suspend fun checkFollowState(epoch: Int) {
        setFollow(FollowUiState.Checking)
        val result = followRepository.isFollowing(mangaId)
        if (epoch != sessionEpoch) return // kết quả về muộn sau khi phiên đã đổi (B16-10)
        val pending = savedStateHandle.get<Boolean>(PENDING_FOLLOW) == true
        savedStateHandle[PENDING_FOLLOW] = false
        when (result) {
            is Resource.Success -> {
                if (result.data) {
                    setFollow(FollowUiState.Following)
                } else {
                    setFollow(FollowUiState.NotFollowing)
                    // H16-5/B16-16: vừa đăng nhập xong từ ♥ → tự follow đúng một lần.
                    if (pending) changeFollow(target = true)
                }
            }

            is Resource.Error -> setFollow(FollowUiState.CheckFailed)
        }
    }

    fun onFollowClick() {
        if (_uiState.value.mangaState !is UiState.Content) return
        when (_uiState.value.follow) {
            FollowUiState.LoggedOut -> {
                // Không gọi API (H16-8). Cờ nằm trong SavedStateHandle nên sống qua process death (B16-16).
                savedStateHandle[PENDING_FOLLOW] = true
                _events.trySend(DetailEvent.OpenLogin)
            }

            FollowUiState.Checking, FollowUiState.Unavailable, is FollowUiState.Updating -> Unit
            FollowUiState.CheckFailed, FollowUiState.NotFollowing -> changeFollow(target = true)
            FollowUiState.Following -> changeFollow(target = false)
        }
    }

    /** Gọi từ `LifecycleResumeEffect`: quay lại Detail mà vẫn LoggedOut (đóng Login) thì bỏ cờ chờ (B16-13). */
    fun onResumed() {
        if (authState == AuthState.LoggedOut) savedStateHandle[PENDING_FOLLOW] = false
    }

    private fun setFollow(state: FollowUiState) {
        _uiState.update { it.copy(follow = state) }
    }

    private fun changeFollow(target: Boolean) {
        if (authState !is AuthState.LoggedIn) return // không bao giờ gọi FollowApi khi chưa đăng nhập
        val epoch = sessionEpoch
        val rollbackState = if (target) FollowUiState.NotFollowing else FollowUiState.Following
        setFollow(FollowUiState.Updating(target))
        // B16-17/B16-18: chỉ chỉnh khi statsState là Content, không xuống âm; trả về mức thay đổi thực tế.
        val appliedDelta = adjustFollows(if (target) 1 else -1)
        followJob = viewModelScope.launch {
            val result =
                if (target) followRepository.follow(mangaId) else followRepository.unfollow(mangaId)
            if (epoch != sessionEpoch) return@launch
            when (result) {
                is Resource.Success -> setFollow(if (target) FollowUiState.Following else FollowUiState.NotFollowing)
                is Resource.Error -> onFollowFailed(
                    target,
                    result.error,
                    rollbackState,
                    appliedDelta,
                    epoch,
                )
            }
        }
    }

    /** Trả về mức thay đổi thực tế (0 nếu `statsState` chưa là Content hoặc đã chạm 0). */
    private fun adjustFollows(delta: Int): Int {
        var applied = 0
        _uiState.update { state ->
            val stats = state.statsState
            if (stats is UiState.Content) {
                val newFollows = (stats.data.follows + delta).coerceAtLeast(0)
                applied = newFollows - stats.data.follows
                state.copy(statsState = UiState.Content(stats.data.copy(follows = newFollows)))
            } else {
                applied = 0
                state
            }
        }
        return applied
    }

    private suspend fun onFollowFailed(
        target: Boolean,
        error: AppError,
        rollbackState: FollowUiState,
        appliedDelta: Int,
        epoch: Int,
    ) {
        // B16-8 [XÁC MINH]: POST lỗi "lạ" (có thể đã follow ở máy khác) → đồng bộ lại theo server, không báo sai.
        if (target && error.isUnexpectedClientError()) {
            val server = followRepository.isFollowing(mangaId)
            if (epoch != sessionEpoch) return
            if (server is Resource.Success) {
                if (server.data) {
                    // Server đã có follow từ trước → số liệu đã gồm nó, bỏ phần cộng lạc quan.
                    adjustFollows(-appliedDelta)
                    setFollow(FollowUiState.Following)
                    return
                }
            }
        }
        // Rollback trạng thái và số liệu (B16-1).
        adjustFollows(-appliedDelta)
        setFollow(rollbackState)
        // B16-3/Q4: hết phiên đã có Toast sẵn có và authState sẽ về LoggedOut; không thêm Snackbar, không mở Login.
        if (error !is AppError.Unauthorized && error != AppError.SessionExpired) {
            _events.send(DetailEvent.ShowError(error))
        }
    }

    private fun isSameSession(old: AuthState, new: AuthState): Boolean =
        old == new
                || (old is AuthState.LoggedIn
                && new is AuthState.LoggedIn
                && (old.userId == null || new.userId == null || old.userId == new.userId))

    /** Http 4xx "lạ" (khác 401/403/404/429): nghi ngờ trạng thái server đã khác client. */
    private fun AppError.isUnexpectedClientError(): Boolean =
        this is AppError.Http && code in 400..499 && code !in setOf(401, 403, 404, 29)

    private fun MangaDetail.toUi() = MangaDetailUi(
        id = id,
        title = title,
        description = description,
        status = status,
        tags = tags.map { it.name },
        authors = authors,
        coverUrl = images.cover(cover, CoverSize.Medium),
        lastChapter = lastChapter,
    )

    private companion object {
        const val PENDING_FOLLOW = "pendingFollow"
    }
}

private inline fun <T, R> Resource<T>.toUiState(transform: (T) -> R): UiState<R> = when (this) {
    is Resource.Success -> UiState.Content(transform(data))
    is Resource.Error -> UiState.Error(error)
}
