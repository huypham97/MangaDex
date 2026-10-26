package com.waka.comic.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.UiState
import com.waka.comic.core.image.ImageUrlBuilder
import com.waka.comic.core.model.Manga
import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.SessionManager
import com.waka.comic.feature.home.HOME_RECENT_ENABLED
import com.waka.comic.feature.home.domain.repository.HomeRepository
import com.waka.comic.feature.home.domain.usecase.LoadHomeBannersUseCase
import com.waka.comic.feature.home.presentation.HomeViewModel.Companion.MIN_REFRESH_MS
import com.waka.comic.feature.home.presentation.model.HomeCategory
import com.waka.comic.feature.home.presentation.model.HomeUiState
import com.waka.comic.feature.home.presentation.model.MangaCardUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Tải từng khối của Trang chủ độc lập nhau (D8): lỗi một khối chỉ làm khối đó hiện lỗi + Thử lại.
 * "Nội dung vừa xem" chỉ hiện khi [HOME_RECENT_ENABLED] và đã đăng nhập (D3, D4).
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HomeRepository,
    private val loadBanners: LoadHomeBannersUseCase,
    private val sessionManager: SessionManager,
    private val images: ImageUrlBuilder,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { loadPublicBlocks() }
        observeRecent()
    }

    /** Kéo-để-làm-mới: tải lại mọi khối song song, chỉ tắt `isRefreshing` khi tất cả xong (và tối thiểu [MIN_REFRESH_MS]). */
    fun refresh() {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val startedAt = System.currentTimeMillis()
            try {
                // coroutineScope chỉ trả về khi mọi coroutine con đã xong.
                coroutineScope {
                    launch { loadPublicBlocks() }
                    if (_uiState.value.showRecent) {
                        currentUserId()?.let { userId -> launch { loadRecent(userId) } }
                    }
                }
                // Tránh icon vừa hiện đã biến mất khi mạng quá nhanh.
                val elapsed = System.currentTimeMillis() - startedAt
                if (elapsed < MIN_REFRESH_MS) delay(MIN_REFRESH_MS - elapsed)
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun retryBanner() {
        _uiState.update { it.copy(banner = UiState.Loading) }
        viewModelScope.launch { loadBanner() }
    }

    fun retry(category: HomeCategory) {
        viewModelScope.launch {
            when (category) {
                HomeCategory.LATEST -> {
                    _uiState.update { it.copy(latest = UiState.Loading) }
                    loadLatest()
                }

                HomeCategory.COMPLETED -> {
                    _uiState.update { it.copy(completed = UiState.Loading) }
                    loadCompleted()
                }

                HomeCategory.RECOMMENDED -> {
                    _uiState.update { it.copy(recommended = UiState.Loading) }
                    loadRecommended()
                }

                HomeCategory.RECENT -> currentUserId()?.let {
                    _uiState.update { s -> s.copy(recent = UiState.Loading) }
                    loadRecent(it)
                }
            }
        }
    }

    private suspend fun loadPublicBlocks() = coroutineScope {
        listOf(
            async { loadBanner() },
            async { loadLatest() },
            async { loadCompleted() },
            async { loadRecommended() },
        ).awaitAll()
    }

    private suspend fun loadBanner() {
        val state = loadBanners().toUiState { it.toBannerUi(images) }
        _uiState.update { it.copy(banner = state) }
    }

    private suspend fun loadLatest() =
        loadCards(repository.getLatest()) { s, v -> s.copy(latest = v) }

    private suspend fun loadCompleted() =
        loadCards(repository.getCompleted()) { s, v -> s.copy(completed = v) }

    private suspend fun loadRecommended() =
        loadCards(repository.getRecommended()) { s, v -> s.copy(recommended = v) }

    private suspend fun loadRecent(userId: String) =
        loadCards(repository.getRecent(userId)) { s, v -> s.copy(recent = v) }

    private fun loadCards(
        result: Resource<List<Manga>>,
        apply: (HomeUiState, UiState<List<MangaCardUi>>) -> HomeUiState,
    ) {
        val state = result.toUiState { it.toCardUi(images) }
        _uiState.update { apply(it, state) }
    }

    /** Đăng nhập (có userId) → hiện và tải khối "vừa xem"; còn lại → ẩn và xoá. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeRecent() {
        viewModelScope.launch {
            sessionManager.authState
                .map { (it as? AuthState.LoggedIn)?.userId }
                .distinctUntilChanged()
                .flatMapLatest { userId ->
                    if (userId == null) {
                        flowOf<List<String>?>(null)
                    } else {
                        repository.observeRecentMangaIds(userId)
                    }
                }
                .distinctUntilChanged()
                .collectLatest { ids ->
                    when {
                        ids == null -> _uiState.update {
                            it.copy(
                                showRecent = false,
                                recent = UiState.Content(emptyList()),
                            )
                        }

                        ids.isEmpty() -> _uiState.update {
                            it.copy(
                                showRecent = true,
                                recent = UiState.Content(emptyList()),
                            )
                        }

                        else -> {
                            _uiState.update {
                                it.copy(
                                    showRecent = true,
                                    recent = if (it.recent is UiState.Content) it.recent else UiState.Loading
                                )
                            }
                            val result = repository.getMangaByIds(ids)
                            val keepPrevious =
                                result is Resource.Error && (_uiState.value.recent as? UiState.Content)?.data?.isNotEmpty() == true
                            if (!keepPrevious) loadCards(result) { s, v -> s.copy(recent = v) }
                        }
                    }
                }
        }
    }

    private fun currentUserId(): String? =
        (sessionManager.authState.value as? AuthState.LoggedIn)?.userId

    private companion object {
        const val MIN_REFRESH_MS = 600L
    }
}
