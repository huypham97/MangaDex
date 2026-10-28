package com.waka.comic.feature.detail.presentation.chapters

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.waka.comic.core.common.Resource
import com.waka.comic.core.database.ReadingHistoryDao
import com.waka.comic.core.model.Chapter
import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.SessionManager
import com.waka.comic.feature.detail.domain.model.ChapterEdges
import com.waka.comic.feature.detail.domain.model.SortOrder
import com.waka.comic.feature.detail.domain.repository.ChapterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ChapterListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val chapterRepository: ChapterRepository,
    private val sessionManager: SessionManager,
    private val readingHistoryDao: ReadingHistoryDao,
) : ViewModel() {

    private val mangaId: String = checkNotNull(savedStateHandle["mangaId"])

    private val sortOrder = MutableStateFlow(SortOrder.LATEST)
    private val apiMarkers = MutableStateFlow<ReadMarkerState>(ReadMarkerState.Idle)
    private val totalChapters = MutableStateFlow<Int?>(null)
    private val edges = MutableStateFlow<ChapterEdges?>(null)

    private val roomIds: Flow<Set<String>> = sessionManager.authState
        .map { (it as? AuthState.LoggedIn)?.userId }
        .distinctUntilChanged()
        .flatMapLatest { userId ->
            if (userId == null) flowOf(emptySet())
            else readingHistoryDao.observeReadChapterIds(userId, mangaId).map { it.toSet() }
        }

    private val readMarkerState: Flow<ReadMarkerState> =
        combine(sessionManager.authState, roomIds, apiMarkers) { auth, room, api ->
            if (auth !is AuthState.LoggedIn) {
                ReadMarkerState.Idle
            } else {
                ReadMarkerState.Success(room + ((api as? ReadMarkerState.Success)?.readChapterIds.orEmpty()))
            }
        }

    val uiState: StateFlow<ChapterListUiState> =
        combine(sortOrder, readMarkerState, totalChapters, edges) { sort, markers, total, e ->
            ChapterListUiState(sort, markers, total, e?.firstChapterId, e?.latestChapterId)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChapterListUiState())

    val chapters: Flow<PagingData<Chapter>> = sortOrder
        .flatMapLatest { sort ->
            chapterRepository.getChapterFeed(mangaId, sort) { total -> totalChapters.value = total }
        }
        .cachedIn(viewModelScope)

    init {
        observeAuthState()
        loadEdges()
    }

    private var edgesJob: Job? = null

    /** Tải id chương đầu/mới nhất (public, không cần đăng nhập). Lỗi → giữ null (2 nút tắt), thử lại ở lần resume sau. */
    private fun loadEdges() {
        if (edgesJob?.isActive == true) return
        edgesJob = viewModelScope.launch {
            val result = chapterRepository.getChapterEdges(mangaId)
            if (result is Resource.Success) edges.value = result.data
        }
    }

    /** Gọi khi quay lại màn: chỉ tải lại nếu lần trước thất bại (chưa có kết quả). */
    fun retryEdgesIfNeeded() {
        if (edges.value == null) loadEdges()
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            // collectLatest: đổi trạng thái đăng nhập giữa lúc đang tải thì huỷ lần tải cũ.
            sessionManager.authState.collectLatest { state ->
                if (state is AuthState.LoggedIn) loadReadMarkers()
                else apiMarkers.value = ReadMarkerState.Idle
            }
        }
    }

    private suspend fun loadReadMarkers() {
        // Đang có kết quả thì giữ nguyên trong lúc làm mới, tránh chương đã đọc bị trắng lại rồi mờ lại.
        if (apiMarkers.value !is ReadMarkerState.Success) {
            apiMarkers.value = ReadMarkerState.Loading
        }
        apiMarkers.value = when (val result = chapterRepository.getReadChapterIds(mangaId)) {
            is Resource.Success -> ReadMarkerState.Success(result.data.toSet())
            is Resource.Error -> ReadMarkerState.Error
        }
    }

    fun onSortToggle() {
        sortOrder.value =
            if (sortOrder.value == SortOrder.LATEST) SortOrder.OLDEST else SortOrder.LATEST
    }

    /** D17: quay lại Detail từ Reader thì tải lại. Không làm gì khi chưa đăng nhập (D8). */
    fun refreshReadMarkers() {
        if (sessionManager.authState.value !is AuthState.LoggedIn) return
        viewModelScope.launch { loadReadMarkers() }
    }
}