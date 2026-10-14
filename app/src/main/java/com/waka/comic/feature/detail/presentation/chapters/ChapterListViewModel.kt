package com.waka.comic.feature.detail.presentation.chapters

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.waka.comic.core.common.Resource
import com.waka.comic.core.model.Chapter
import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.SessionManager
import com.waka.comic.feature.detail.domain.model.SortOrder
import com.waka.comic.feature.detail.domain.repository.ChapterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChapterListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val chapterRepository: ChapterRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val mangaId: String = checkNotNull(savedStateHandle["mangaId"])

    private val sortOrder = MutableStateFlow(SortOrder.LATEST)
    private val readMarkers = MutableStateFlow<ReadMarkerState>(ReadMarkerState.Idle)
    private val totalChapters = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<ChapterListUiState> =
        combine(sortOrder, readMarkers, totalChapters) { sort, markers, total ->
            ChapterListUiState(sort, markers, total)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChapterListUiState())

    val chapters: Flow<PagingData<Chapter>> = sortOrder
        .flatMapLatest { sort ->
            chapterRepository.getChapterFeed(mangaId, sort) { total -> totalChapters.value = total }
        }
        .cachedIn(viewModelScope)

    init {
        observeAuthState()
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            // collectLatest: đổi trạng thái đăng nhập giữa lúc đang tải thì huỷ lần tải cũ.
            sessionManager.authState.collectLatest { state ->
                if (state is AuthState.LoggedIn) loadReadMarkers()
                else readMarkers.value = ReadMarkerState.Idle
            }
        }
    }

    private suspend fun loadReadMarkers() {
        // Đang có kết quả thì giữ nguyên trong lúc làm mới, tránh chương đã đọc bị trắng lại rồi mờ lại.
        if (readMarkers.value !is ReadMarkerState.Success) {
            readMarkers.value = ReadMarkerState.Loading
        }
        readMarkers.value = when (val result = chapterRepository.getReadChapterIds(mangaId)) {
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