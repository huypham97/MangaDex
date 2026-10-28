package com.waka.comic.feature.search.presentation

import androidx.compose.runtime.Immutable
import com.waka.comic.core.common.UiState
import com.waka.comic.core.model.MangaListItem

/** Tab kết quả. "Truyện kiểu mới" bị ẩn (ngoài phạm vi). */
enum class SearchTab { ALL, AUTHORS }

/**
 * Idle: chưa có từ khoá. Suggesting: đang gõ, hiện gợi ý. Results: đã Enter, hiện kết quả phân trang.
 */
enum class SearchMode { Idle, Suggesting, Results }

/** Truyện kèm URL bìa đã ghép (`ImageUrlBuilder`). */
@Immutable
data class SearchItemUi(val item: MangaListItem, val coverUrl: String?)

@Immutable
data class SearchDiscover(val top: List<SearchItemUi>, val recommended: List<SearchItemUi>)

@Immutable
data class SearchUiState(
    val query: String,
    val mode: SearchMode,
    val tab: SearchTab,
    val suggestions: UiState<List<SearchItemUi>>,
)
