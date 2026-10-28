package com.waka.comic.feature.library.presentation

import androidx.compose.runtime.Immutable
import com.waka.comic.core.common.AppError
import com.waka.comic.core.model.MangaListItem

/** Hàng trong Tủ truyện: truyện + URL bìa đã ghép (`ImageUrlBuilder`). */
@Immutable
data class LibraryItemUi(val item: MangaListItem, val coverUrl: String?)

enum class LibraryTab { Reading, Following }

val visibleTabs: List<LibraryTab> = listOf(LibraryTab.Reading, LibraryTab.Following)

@Immutable
data class ReadingItemUi(
    val mangaId: String,
    val title: String?,
    val coverUrl: String?,
    val readCount: Int,
    val totalChapters: Int?,
    val currentChapter: String?,
)

sealed interface ReadingState {
    data object Loading : ReadingState
    data class Content(val items: List<ReadingItemUi>) : ReadingState
}

/**
 * Trạng thái giao diện của màn hình Tủ truyện
 *
 * @property selectionActive Cờ xác định chế độ màn hình. Nếu `true`, giao diện sẽ kích hoạt hiển thị
 * thanh tiêu đề sửa đổi (`LibrarySelectionHeader`) và mở các ô vuông tích chọn (Checkbox) ở từng hàng truyện.
 * @property selectedIds Tập hợp chứa tất cả các mã ID truyện hiện đang được người dùng tích dấu chọn xanh.
 * Sử dụng kiểu cấu trúc `Set` để đảm bảo tốc độ kiểm tra trạng thái tích chọn trên từng hàng UI đạt vận tốc tuyệt đối O(1).
 * @property deleting Cờ báo trạng thái hệ thống đang gọi API xóa ngầm hàng loạt lên máy chủ.
 * Khi bằng `true`, UI sẽ kích hoạt màn hình phủ mờ kèm vòng xoay tải dữ liệu (CircularProgressIndicator) để khóa tương tác của người dùng.
 */
@Immutable
data class LibraryUiState(
    val selectionActive: Boolean = false,
    val selectedIds: Set<String> = emptySet(),
    val deleting: Boolean = false,
    val tab: LibraryTab = LibraryTab.Following,
)

sealed interface LibraryEvent {
    /** Xóa một phần/thất bại: [count] mục còn lại; [error] của mục lỗi đầu tiên (429 → `error_rate_limited`). */
    data class DeleteFailed(val count: Int, val error: AppError?) : LibraryEvent
}
