package com.waka.comic.feature.browse.presentation

import androidx.compose.runtime.Immutable
import com.waka.comic.core.common.UiState
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.core.model.Tag
import com.waka.comic.feature.browse.domain.model.BrowseCategory
import com.waka.comic.feature.browse.domain.model.BrowseStatus

/** Một ô trong lưới: truyện + URL bìa đã ghép (`ImageUrlBuilder`). */
@Immutable
data class BrowseItemUi(val item: MangaListItem, val coverUrl: String?)

/**
 * Trạng thái phần đầu màn (tab thể loại, toggle). Danh sách truyện đi riêng qua `PagingData`.
 * Chỉ RECOMMENDED có bộ lọc (Q5); Thiếu nhi/Khác bị ẩn (Q6).
 */
@Immutable
data class BrowseUiState(
    val category: BrowseCategory,
    val status: BrowseStatus?,
    val selectedTagId: String?,
    val tagsState: UiState<List<Tag>>,
    val hasActiveFilter: Boolean,
) {
    val showFilters: Boolean get() = category == BrowseCategory.RECOMMENDED
}
