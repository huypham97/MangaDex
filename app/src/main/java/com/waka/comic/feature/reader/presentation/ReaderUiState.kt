package com.waka.comic.feature.reader.presentation

import androidx.compose.runtime.Immutable
import com.waka.comic.core.common.UiState
import com.waka.comic.core.model.Chapter
import com.waka.comic.feature.reader.domain.model.ChapterNavigation

/** Một ảnh trang: [fileName] làm key ổn định, [url] có thể đổi khi at-home được lấy lại. */
@Immutable
data class ReaderPageUi(val fileName: String, val url: String)

/** Chế độ đọc: cuộn dọc liên tục, hoặc lật trang ngang trái→phải / phải→trái (manga). */
enum class ReaderMode { VERTICAL, HORIZONTAL_LTR, HORIZONTAL_RTL }

/** Nền Reader. Màu thật lấy từ theme tại UI (không hardcode ở ViewModel). */
enum class ReaderBackground { BLACK, GRAY, WHITE }

@Immutable
data class ReaderPagesUi(
    val pages: List<ReaderPageUi>,
    val fetchedAtMillis: Long,
)

/** Panel thay hàng "‹ Chương ›" ở thanh dưới. */
enum class ReaderPanel { None, Brightness }

@Immutable
data class ReaderUiState(
    /** Tên truyện (top bar) và chương cuối theo API (Mục lục "Đã ra X/Y"). */
    val mangaTitle: String = "",
    val lastChapter: String? = null,
    val chapter: Chapter? = null,
    val pages: UiState<ReaderPagesUi> = UiState.Loading,
    val navigation: ChapterNavigation? = null,
    val isControlsVisible: Boolean = true,
    val panel: ReaderPanel = ReaderPanel.None,
    val isDrawerVisible: Boolean = false,
    /** `null` = theo độ sáng hệ thống cho tới khi người dùng chỉnh lần đầu. */
    val brightness: Float? = null,
    /** Chương đã đọc (Room ∪ API) cho Mục lục (PBI-24). Rỗng khi chưa đăng nhập. */
    val readChapterIds: Set<String> = emptySet(),
    /** Đã tra xong vị trí đọc dở (kể cả không có). Trước đó KHÔNG được lưu vị trí, kẻo đè giá trị đã lưu bằng 0. */
    val positionReady: Boolean = false,
    /** Index cần cuộn tới khi mở lại chương (> 0, đã kiểm tra < tổng trang); null = không khôi phục / đã xử lý xong. */
    val restoredPage: Int? = null,
    val readerMode: ReaderMode = ReaderMode.VERTICAL,
    val background: ReaderBackground = ReaderBackground.BLACK,
    val lockRotation: Boolean = false,
    val keepScreenOn: Boolean = true,
    val volumeKeysPaging: Boolean = false,
    val isSettingsVisible: Boolean = false,
)
