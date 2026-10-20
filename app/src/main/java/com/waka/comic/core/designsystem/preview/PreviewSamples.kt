package com.waka.comic.core.designsystem.preview

import com.waka.comic.core.model.AuthorRef
import com.waka.comic.core.model.Chapter
import com.waka.comic.core.model.CoverRef
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.core.model.MangaStatus
import com.waka.comic.core.model.Tag
import com.waka.comic.feature.auth.domain.model.UserProfile
import com.waka.comic.feature.detail.domain.model.MangaStats
import com.waka.comic.feature.detail.presentation.model.MangaDetailUi

/**
 * Dữ liệu mẫu dùng chung cho các `@Preview` (không dùng ở màn thật).
 * Mọi URL ảnh đều để null để preview không phụ thuộc mạng.
 */
internal object PreviewSamples {
    fun author(id: String = "author-1", name: String = "Tác giả A") = AuthorRef(id, name)

    fun chapter(
        id: String = "chapter-1",
        volume: String? = null,
        number: String? = "1",
        title: String? = null,
        pages: Int = 18,
        externalUrl: String? = null,
        isUnavailable: Boolean = false,
        language: String? = "vi",
    ) = Chapter(
        id = id,
        volume = volume,
        number = number,
        title = title,
        pages = pages,
        externalUrl = externalUrl,
        isUnavailable = isUnavailable,
        language = language,
    )

    fun chapters(count: Int = 5): List<Chapter> = List(count) { index ->
        chapter(
            id = "chapter-$index",
            volume = if (index % 2 == 0) "1" else null,
            number = "${index + 1}",
            title = if (index % 3 == 0) "Tên chương khá dài để kiểm tra cắt dòng" else null,
        )
    }

    fun mangaListItem(
        id: String = "manga-1",
        title: String = "Truyện mẫu",
        cover: CoverRef? = null,
        authors: List<AuthorRef> = listOf(author()),
        tags: List<Tag> = listOf(Tag("tag-1", "Action"), Tag("tag-2", "Fantasy")),
        status: MangaStatus? = MangaStatus.ONGOING,
        follows: Int? = 12_345,
        ratingAverage: Double? = 8.7,
    ) = MangaListItem(
        id = id,
        title = title,
        cover = cover,
        authors = authors,
        tags = tags,
        status = status,
        follows = follows,
        ratingAverage = ratingAverage,
    )

    fun mangaDetail(
        id: String = "manga-1",
        title: String = "Truyện mẫu",
        description: String? = "Một mô tả ngắn về truyện mẫu.",
        status: MangaStatus? = MangaStatus.ONGOING,
        tags: List<String> = listOf("Action", "Fantasy", "Romance"),
        authors: List<AuthorRef> = listOf(author()),
        coverUrl: String? = null,
        lastChapter: String? = "120",
    ) = MangaDetailUi(
        id = id,
        title = title,
        description = description,
        status = status,
        tags = tags,
        authors = authors,
        coverUrl = coverUrl,
        lastChapter = lastChapter,
    )

    fun stats(follows: Int = 12_345, ratingAverage: Double? = 8.7) =
        MangaStats(follows, ratingAverage)

    fun userProfile(id: String = "user-1", username: String = "waka_reader") =
        UserProfile(id, username)
}
