package com.waka.comic.feature.home.presentation

import com.waka.comic.core.common.UiState
import com.waka.comic.feature.home.presentation.model.BannerUi
import com.waka.comic.feature.home.presentation.model.HomeUiState
import com.waka.comic.feature.home.presentation.model.MangaCardUi

/** Dữ liệu mẫu chỉ dùng cho `@Preview`. Màn thật lấy dữ liệu từ `HomeViewModel`. */
internal object HomeSampleData {
    fun cards(prefix: String, count: Int = 10): List<MangaCardUi> =
        List(count) { MangaCardUi(id = "$prefix-$it", title = "$prefix ${it + 1}", coverUrl = null) }

    fun banners(count: Int = 5): List<BannerUi> =
        List(count) { BannerUi(id = "banner-$it", title = "Truyện nổi bật ${it + 1}", author = "Tác giả ${it + 1}", coverUrl = null) }

    fun content(showRecent: Boolean = true) = HomeUiState(
        banner = UiState.Content(banners()),
        latest = UiState.Content(cards("Mới nhất")),
        completed = UiState.Content(cards("Hoàn thành")),
        recommended = UiState.Content(cards("Đề xuất")),
        recent = UiState.Content(cards("Vừa xem", 6)),
        showRecent = showRecent,
    )
}
