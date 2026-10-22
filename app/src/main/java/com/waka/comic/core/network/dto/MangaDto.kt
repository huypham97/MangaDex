package com.waka.comic.core.network.dto

import com.waka.comic.core.common.pickLocalized
import com.waka.comic.core.model.AuthorRef
import com.waka.comic.core.model.CoverRef
import com.waka.comic.core.model.Manga
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

/** Response của `GET /manga` (chỉ field đang dùng; field lạ bị bỏ qua nhờ `ignoreUnknownKeys`). */
@Serializable
data class MangaListResponseDto(
    val data: List<MangaDto> = emptyList(),
    val total: Int = 0,
)

@Serializable
data class MangaDto(
    val id: String,
    val attributes: MangaAttributesDto = MangaAttributesDto(),
    val relationships: List<RelationshipDto> = emptyList(),
)

@Serializable
data class MangaAttributesDto(
    /** Mã ngôn ngữ → tiêu đề. */
    val title: Map<String, String> = emptyMap(),
    val altTitles: List<Map<String, String>> = emptyList(),
    val originalLanguage: String? = null,
    val description: Map<String, String> = emptyMap(),
    val status: String? = null,
    val lastChapter: String? = null,
    /** `safe | suggestive | erotica | pornographic`*/
    val contentRating: String? = null,
    val tags: List<TagDto> = emptyList(),
)

@Serializable
data class TagDto(
    val id: String,
    val attributes: TagAttributesDto = TagAttributesDto(),
)

/** [group]: `genre` / `theme` / `format` / `content`. */
@Serializable
data class TagAttributesDto(
    val name: Map<String, String> = emptyMap(),
    val group: String? = null,
)

/**
 * Quan hệ đi kèm khi `includes[]` được truyền. `attributes` phụ thuộc [type] (`cover_art` → `fileName`,
 * `author` → `name`) nên giữ dạng [JsonObject] và đọc từng trường cần.
 */
@Serializable
data class RelationshipDto(
    val id: String,
    val type: String,
    val attributes: JsonObject? = null,
)

private fun JsonObject.string(key: String): String? = get(key)?.jsonPrimitive?.contentOrNull

/**
 * Chuyển DTO → domain. Tiêu đề: tiếng Việt (có thể nằm trong `altTitles`) → tiếng Anh → ngôn ngữ gốc → phần tử đầu;
 * không có gì thì chuỗi rỗng (UI vẫn hiển thị được thẻ).
 */
fun MangaDto.toDomain(): Manga {
    val vietnamese = attributes.title["vi"] ?: attributes.altTitles.firstNotNullOfOrNull { it["vi"] }
    val title = vietnamese?.takeIf { it.isNotBlank() }
        ?: attributes.title.pickLocalized(originalLanguage = attributes.originalLanguage)
    val cover = relationships.firstOrNull { it.type == "cover_art" }
        ?.attributes?.string("fileName")
        ?.let { CoverRef(mangaId = id, fileName = it) }
    val authors = relationships
        .filter { it.type == "author" }
        .mapNotNull { rel -> rel.attributes?.string("name")?.let { AuthorRef(rel.id, it) } }
    return Manga(id = id, title = title, authors = authors, cover = cover)
}
