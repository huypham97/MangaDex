package com.waka.comic.core.network.dto

import com.waka.comic.core.common.pickLocalized
import com.waka.comic.core.model.ContentRating
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.core.model.MangaStatus
import com.waka.comic.core.model.Tag

/**
 * DTO → [MangaListItem]. Tiêu đề/bìa/tác giả dùng chung quy tắc với [toDomain]; tag đã chọn ngôn ngữ
 * (`pickLocalized`), tag tên rỗng bị bỏ (Q7: tên phần lớn chỉ có tiếng Anh).
 */
fun MangaDto.toListItem(): MangaListItem {
    val base = toDomain()
    val tags = attributes.tags.mapNotNull { tag ->
        tag.attributes.name.pickLocalized().takeIf { it.isNotBlank() }?.let { Tag(tag.id, it) }
    }
    return MangaListItem(
        id = id,
        title = base.title,
        cover = base.cover,
        authors = base.authors,
        tags = tags,
        status = MangaStatus.fromApi(attributes.status),
        contentRating = ContentRating.fromApi(attributes.contentRating),
        lastChapter = attributes.lastChapter,
    )
}
