package com.waka.comic.feature.home.presentation

import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.UiState
import com.waka.comic.core.image.CoverSize
import com.waka.comic.core.image.ImageUrlBuilder
import com.waka.comic.core.model.Manga
import com.waka.comic.feature.home.presentation.model.BannerUi
import com.waka.comic.feature.home.presentation.model.MangaCardUi

internal fun Manga.toCardUi(images: ImageUrlBuilder) = MangaCardUi(
    id = id,
    title = title,
    coverUrl = images.cover(cover, CoverSize.Small),
)

internal fun Manga.toBannerUi(images: ImageUrlBuilder) = BannerUi(
    id = id,
    title = title,
    author = authors.firstOrNull()?.name, // ẩn nếu thiếu
    coverUrl = images.cover(cover, CoverSize.Medium),
)

/** [Resource] → [UiState]: thành công thành `Content` (kể cả rỗng, UI tự ẩn khối), lỗi giữ nguyên `AppError`. */
internal fun <T, R> Resource<List<T>>.toUiState(transform: (T) -> R): UiState<List<R>> = when (this) {
    is Resource.Success -> UiState.Content(data.map(transform))
    is Resource.Error -> UiState.Error(error)
}
