package com.waka.comic.feature.detail.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.safeApiCall
import com.waka.comic.core.model.Chapter
import com.waka.comic.core.network.MangaApi
import com.waka.comic.core.network.dto.toDomain
import com.waka.comic.core.paging.OffsetPage
import com.waka.comic.core.paging.OffsetPagingSource
import com.waka.comic.feature.detail.domain.model.ChapterEdges
import com.waka.comic.feature.detail.domain.model.SortOrder
import com.waka.comic.feature.detail.domain.repository.ChapterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ChapterRepositoryImpl @Inject constructor(
    private val api: MangaApi,
) : ChapterRepository {

    override fun getChapterFeed(
        mangaId: String,
        sort: SortOrder,
        onTotal: (Int) -> Unit,
    ): Flow<PagingData<Chapter>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE,
            prefetchDistance = PREFETCH_DISTANCE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = {
            var languages: List<String>? = null
            OffsetPagingSource { offset, limit ->
                val order = if (sort == SortOrder.LATEST) DESC else ASC
                if (offset == 0) {
                    var response = api.getFeed(
                        mangaId,
                        limit,
                        0,
                        LANGUAGE_FALLBACK.first(),
                        orderChapter = order,
                    )
                    languages = LANGUAGE_FALLBACK.first()
                    for (candidate in LANGUAGE_FALLBACK.drop(1)) {
                        if (response.total > 0) break
                        response = api.getFeed(mangaId, limit, 0, candidate, orderChapter = order)
                        languages = candidate
                    }
                    onTotal(response.total)
                    OffsetPage(response.data.map { it.toDomain() }, response.total)
                } else {
                    val response =
                        api.getFeed(mangaId, limit, offset, languages, orderChapter = order)
                    OffsetPage(response.data.map { it.toDomain() }, response.total)
                }
            }
        }
    ).flow

    override suspend fun getChapterEdges(mangaId: String): Resource<ChapterEdges> = safeApiCall {
        for (languages in LANGUAGE_FALLBACK) {
            val latest =
                api.getFeed(mangaId, limit = 1, translatedLanguage = languages, orderChapter = DESC)
            if (latest.total <= 0) continue
            val latestId = latest.data.firstOrNull()?.id
            val firstId = if (latest.total == 1) {
                latestId
            }
            else {
                api.getFeed(
                    mangaId,
                    limit = 1,
                    translatedLanguage = languages,
                    orderChapter = ASC
                ).data.firstOrNull()?.id
            }
            return@safeApiCall ChapterEdges(firstId, latestId)
        }
        ChapterEdges(null, null)
    }

    override suspend fun getReadChapterIds(mangaId: String): Resource<List<String>> =
        safeApiCall { api.getReadMarkers(mangaId).data }

    private companion object {
        const val PAGE_SIZE = 100
        const val PREFETCH_DISTANCE = 20
        const val DESC = "desc"
        const val ASC = "asc"

        /** vi → en → mọi ngôn ngữ (null). */
        val LANGUAGE_FALLBACK: List<List<String>?> = listOf(listOf("vi"), listOf("en"), null)
    }
}