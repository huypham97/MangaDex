package com.waka.comic.feature.detail.presentation.chapters

import androidx.compose.runtime.Immutable
import com.waka.comic.feature.detail.domain.model.SortOrder

/** [totalChapters] null cho tới khi trang đầu của danh sách tải xong. */
@Immutable
data class ChapterListUiState(
    val sortOrder: SortOrder = SortOrder.LATEST,
    val readMarkerState: ReadMarkerState = ReadMarkerState.Idle,
    val totalChapters: Int? = null,
    val firstChapterId: String? = null,
    val latestChapterId: String? = null,
)

/**
 * Trạng thái đánh dấu đã đọc. Chỉ [Success] làm mờ chương (D5); [Error]/[Idle]/[Loading] không mờ chương nào (D7, D8).
 */
sealed interface ReadMarkerState {
    data object Idle : ReadMarkerState
    data object Loading : ReadMarkerState
    data class Success(val readChapterIds: Set<String>) : ReadMarkerState
    data object Error : ReadMarkerState
}
