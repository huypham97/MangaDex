package com.waka.comic.feature.detail.data

import com.waka.comic.core.common.pickLocalized
import com.waka.comic.core.model.MangaStatus
import com.waka.comic.core.model.Tag
import com.waka.comic.core.network.dto.MangaDto
import com.waka.comic.core.network.dto.StatisticsDetailDto
import com.waka.comic.core.network.dto.toDomain
import com.waka.comic.feature.detail.domain.model.MangaDetail
import com.waka.comic.feature.detail.domain.model.MangaStats

private const val GENRE_GROUP = "genre"

fun MangaDto.toDetail(): MangaDetail {
    val base = toDomain()   // tiêu đề, tác giả, bìa dùng chung với Home
    val genres = attributes.tags
        .filter { it.attributes.group == GENRE_GROUP }
        .mapNotNull { tag ->
            tag.attributes.name.pickLocalized().takeIf { it.isNotBlank() }?.let { Tag(tag.id, it) }
        }
    return MangaDetail(
        id = id,
        title = base.title,
        description = attributes.description
            .pickLocalized(originalLanguage = attributes.originalLanguage)
            .takeIf { it.isNotBlank() },
        status = MangaStatus.fromApi(attributes.status),
        tags = genres,
        authors = base.authors,
        cover = base.cover,
        lastChapter = attributes.lastChapter?.takeIf { it.isNotBlank() && it != "0" }
    )
}

fun StatisticsDetailDto.toStats() = MangaStats(follows = follows, ratingAverage = rating.average)