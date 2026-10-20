package com.waka.comic.feature.browse.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.UiState
import com.waka.comic.core.image.CoverSize
import com.waka.comic.core.image.ImageUrlBuilder
import com.waka.comic.core.model.Tag
import com.waka.comic.feature.browse.domain.model.BrowseCategory
import com.waka.comic.feature.browse.domain.model.BrowseQuery
import com.waka.comic.feature.browse.domain.model.BrowseStatus
import com.waka.comic.feature.browse.domain.repository.BrowseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Browse theo mục. Đổi toggle/tab chỉ đổi [query] (không tạo ViewModel mới); `flatMapLatest` huỷ truy vấn cũ
 * (B09-4, B09-5). `status` và `tag` nằm trong `SavedStateHandle` nên sống qua process death (B09-17).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BrowseViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: BrowseRepository,
    private val images: ImageUrlBuilder,
) : ViewModel() {

    // Tên khoá = tên thuộc tính của `BrowseRoute(val category: String)`. Lạ/RECENT → LATEST (B09-12, X-9).
    val category: BrowseCategory = BrowseCategory.fromRoute(savedStateHandle[ARG_CATEGORY])

    private val isRecommended = category == BrowseCategory.RECOMMENDED

    private val statusName = savedStateHandle.getStateFlow<String?>(
        KEY_STATUS,
        BrowseStatus.ONGOING.name,
    )
    private val tagId = savedStateHandle.getStateFlow<String?>(KEY_TAG, null)
    private val tagsState = MutableStateFlow<UiState<List<Tag>>>(UiState.Loading)

    private val query: Flow<BrowseQuery> =
        combine(statusName, tagId) { status, tag -> buildQuery(status, tag) }
            .distinctUntilChanged()

    /** Cache theo `viewModelScope`: xoay màn không tải lại trang (B09-16), Back từ Detail giữ dữ liệu (H09-7). */
    val items: Flow<PagingData<BrowseItemUi>> = query
        .flatMapLatest { repository.getMangaPage(it) }
        .map { data -> data.map { BrowseItemUi(it, images.cover(it.cover, CoverSize.Medium)) } }
        .cachedIn(viewModelScope)

    val uiState: StateFlow<BrowseUiState> =
        combine(query, tagsState) { q, tags -> buildState(q, tags) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = buildState(
                    buildQuery(statusName.value, tagId.value),
                    UiState.Loading,
                ),
            )

    init {
        retryTags()
    }

    fun retryTags() {
        if (!isRecommended) return
        viewModelScope.launch {
            tagsState.value = UiState.Loading
            when (val result = repository.getGenreTags()) {
                is Resource.Success -> {
                    tagsState.value = UiState.Content(result.data) // rỗng → chỉ "Tất cả" (B09-2)
                    val selected = tagId.value
                    if (selected != null && result.data.none { it.id == selected }) onTagSelected(
                        null
                    )
                }

                is Resource.Error -> {
                    tagsState.value = UiState.Error(result.error)
                    // Tab khôi phục sau process death mà không dựng được thanh tab: bỏ để khỏi lọc ngầm.
                    if (tagId.value != null) onTagSelected(null)
                }
            }
        }
    }

    fun onStatusSelected(status: BrowseStatus) {
        if (isRecommended) savedStateHandle[KEY_STATUS] = status.name
    }

    /** [id] null = tab "Tất cả". */
    fun onTagSelected(id: String?) {
        if (isRecommended) savedStateHandle[KEY_TAG] = id
    }

    /** B09-3: về mặc định (Đang ra, Tất cả). */
    fun onClearFilters() {
        savedStateHandle[KEY_STATUS] = BrowseStatus.ONGOING.name
        savedStateHandle[KEY_TAG] = null
    }

    private fun buildQuery(statusName: String?, tagId: String?): BrowseQuery =
        if (isRecommended) {
            BrowseQuery(
                category = category,
                status = BrowseStatus.entries.firstOrNull { it.name == statusName }
                    ?: BrowseStatus.ONGOING,
                tagId = tagId,
            )
        } else {
            BrowseQuery(category) // LATEST/COMPLETED không toggle, không tab (H09-10)
        }

    private fun buildState(q: BrowseQuery, tags: UiState<List<Tag>>) = BrowseUiState(
        category = category,
        status = q.status,
        selectedTagId = q.tagId,
        tagsState = tags,
        hasActiveFilter = q.tagId != null || (q.status != null && q.status != BrowseStatus.ONGOING),
    )

    private companion object {
        const val ARG_CATEGORY = "category"
        const val KEY_STATUS = "browseStatus"
        const val KEY_TAG = "browseTag"
    }
}