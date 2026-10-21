package com.waka.comic.core.designsystem.preview

import com.waka.comic.core.model.AuthorRef
import com.waka.comic.core.model.Chapter
import com.waka.comic.core.model.CoverRef
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.core.model.MangaStatus
import com.waka.comic.core.model.Tag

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
