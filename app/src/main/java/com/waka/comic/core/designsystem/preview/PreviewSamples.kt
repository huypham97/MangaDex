package com.waka.comic.core.designsystem.preview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.waka.comic.core.model.AuthorRef
import com.waka.comic.core.model.Chapter
import com.waka.comic.core.model.ContentRating
import com.waka.comic.core.model.CoverRef
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.core.model.MangaStatus
import com.waka.comic.core.model.Tag
import com.waka.comic.feature.library.presentation.LibraryItemUi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Dữ liệu mẫu dùng chung cho `@Preview` của các thành phần core. Màn thật không dùng tới. */
internal object PreviewData {

    fun manga(
        id: String = "manga-1",
        title: String = "Truyện mẫu",
        cover: Boolean = false,
        authors: List<String> = listOf("Tác giả mẫu"),
        tags: List<String> = listOf("Action", "Fantasy"),
        status: MangaStatus? = MangaStatus.ONGOING,
        follows: Int? = 12_345,
        ratingAverage: Double? = 8.4,
    ) = MangaListItem(
        id = id,
        title = title,
        cover = if (cover) CoverRef(mangaId = id, fileName = "$id-cover.jpg") else null,
        authors = authors.mapIndexed { index, name -> AuthorRef(id = "$id-author-$index", name = name) },
        tags = tags.mapIndexed { index, name -> Tag(id = "$id-tag-$index", name = name) },
        status = status,
        follows = follows,
        ratingAverage = ratingAverage,
    )

    fun mangas(count: Int = 6): List<MangaListItem> =
        List(count) { manga(id = "manga-$it", title = "Truyện mẫu ${it + 1}") }

    fun tags(count: Int = 5): List<Tag> = List(count) { Tag(id = "tag-$it", name = "Thể loại ${it + 1}") }

    /** Một chương đọc được bình thường. */
    fun chapter(
        id: String = "chapter-1",
        number: String? = "1",
        isUnavailable: Boolean = false,
        externalUrl: String? = null,
    ) = Chapter(
        id = id,
        volume = "1",
        number = number,
        title = "Chương mẫu",
        pages = 20,
        externalUrl = externalUrl,
        isUnavailable = isUnavailable,
        language = "vi",
    )

    fun chapters(count: Int = 5): List<Chapter> =
        List(count) { chapter(id = "chapter-${it + 1}", number = "${it + 1}") }
}

/**
 * Dữ liệu mẫu + tiện ích dựng `LazyPagingItems` cho `@Preview` của toàn app.
 *
 * `LazyPagingItems` không thể khởi tạo trực tiếp, nên preview dùng:
 * - [previewPagingItems] cho trạng thái có dữ liệu / rỗng (`PagingData.from`).
 * - [loadingPagingItems] cho trạng thái `LoadState.Loading` (nguồn treo vô hạn).
 * - [errorPagingItems] cho trạng thái `LoadState.Error`.
 */
internal fun sampleMangaListItems(count: Int = 12, prefix: String = "Truyện mẫu"): List<MangaListItem> =
    List(count) { index ->
        MangaListItem(
            id = "$prefix-${index + 1}",
            title = "$prefix ${index + 1}",
            authors = listOf(AuthorRef(id = "author-${index + 1}", name = "Tác giả ${index + 1}")),
            tags = listOf(Tag("tag-a", "Hành động"), Tag("tag-b", "Phiêu lưu")),
            status = if (index % 2 == 0) MangaStatus.ONGOING else MangaStatus.COMPLETED,
            follows = 1_200 + index,
            ratingAverage = 4.5,
            contentRating = ContentRating.SAFE,
        )
    }

@Composable
internal fun <T : Any> previewPagingItems(data: List<T>): LazyPagingItems<T> {
    val flow: Flow<PagingData<T>> = remember(data) { flowOf(PagingData.from(data)) }
    return flow.collectAsLazyPagingItems()
}

internal fun sampleLibraryItems(count: Int = 6) = sampleMangaListItems(count, "Tủ truyện").map { LibraryItemUi(it, null) }
