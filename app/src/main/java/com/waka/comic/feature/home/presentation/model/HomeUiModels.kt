package com.waka.comic.feature.home.presentation.model

import androidx.compose.runtime.Immutable
import com.waka.comic.core.common.UiState

/** Thẻ truyện trong carousel. [coverUrl] đã được ghép sẵn; null → hiện placeholder. */
@Immutable
data class MangaCardUi(
    val id: String,
    val title: String,
    val coverUrl: String?,
)

/** Một banner (top truyện nổi bật). */
@Immutable
data class BannerUi(
    val id: String,
    val title: String,
    val author: String?,
    val coverUrl: String?,
)

/** Các khối carousel có nút "Tất cả" và có thể thử lại. */
enum class HomeCategory { LATEST, COMPLETED, RECOMMENDED, RECENT }

/**
 * Toàn bộ trạng thái màn Trang chủ. Mỗi khối có [UiState] riêng.
 * [showRecent] = false ẩn hẳn khối "Nội dung vừa xem" (chưa đăng nhập hoặc tính năng chưa bật).
 */
@Immutable
data class HomeUiState(
    val banner: UiState<List<BannerUi>> = UiState.Loading,
    val latest: UiState<List<MangaCardUi>> = UiState.Loading,
    val completed: UiState<List<MangaCardUi>> = UiState.Loading,
    val recommended: UiState<List<MangaCardUi>> = UiState.Loading,
    val recent: UiState<List<MangaCardUi>> = UiState.Content(emptyList()),
    val showRecent: Boolean = false,
    val isRefreshing: Boolean = false,
)
