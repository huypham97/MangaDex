package com.waka.comic.feature.search.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.safeApiCall
import com.waka.comic.core.config.CatalogConfig
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.core.network.AuthorApi
import com.waka.comic.core.network.MangaApi
import com.waka.comic.core.network.MangaStatsEnricher
import com.waka.comic.core.network.dto.toListItem
import com.waka.comic.core.paging.OffsetPage
import com.waka.comic.core.paging.OffsetPagingSource
import com.waka.comic.feature.browse.data.MANGADEX_MAX_OFFSET
import com.waka.comic.feature.search.domain.model.AuthorItem
import com.waka.comic.feature.search.domain.repository.SearchRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchRepositoryImpl @Inject constructor(
    private val mangaApi: MangaApi,
    private val authorApi: AuthorApi,
    private val statsEnricher: MangaStatsEnricher,
) : SearchRepository {

    override suspend fun suggest(
        query: String,
        limit: Int,
    ): Resource<List<MangaListItem>> = safeApiCall {
        mangaApi.getMangaList(
            limit = limit,
            title = query,
            orderRelevance = DESC,
            hasAvailableChapters = CatalogConfig.hasAvailableChaptersParam,
        ).data.map { it.toListItem() }
    }

    override fun searchManga(query: String): Flow<PagingData<MangaListItem>> = Pager(
        config = pagingConfig(),
        pagingSourceFactory = {
            OffsetPagingSource(
                idOf = { it.id },
                maxOffset = MANGADEX_MAX_OFFSET,
            ) { offset, limit ->
                val response = mangaApi.getMangaList(
                    limit = limit,
                    offset = offset,
                    title = query,
                    orderRelevance = DESC,
                    hasAvailableChapters = CatalogConfig.hasAvailableChaptersParam,
                )
                OffsetPage(
                    items = statsEnricher.enrich(response.data.map { it.toListItem() }),
                    total = response.total,
                )
            }
        },
    ).flow

    override suspend fun getTopManga(limit: Int): Resource<List<MangaListItem>> = safeApiCall {
        statsEnricher.enrich(
            mangaApi.getMangaList(
                limit = limit,
                orderFollowedCount = DESC,
                hasAvailableChapters = CatalogConfig.hasAvailableChaptersParam,
            ).data.map { it.toListItem() },
        )
    }

    override suspend fun getRecommendedManga(limit: Int): Resource<List<MangaListItem>> =
        safeApiCall {
            statsEnricher.enrich(
                mangaApi.getMangaList(
                    limit = limit,
                    orderRating = DESC,
                    hasAvailableChapters = CatalogConfig.hasAvailableChaptersParam,
                ).data.map { it.toListItem() },
            )
        }

    override fun searchAuthors(query: String): Flow<PagingData<AuthorItem>> = Pager(
        config = pagingConfig(),
        pagingSourceFactory = {
            OffsetPagingSource(
                idOf = { it.id },
                maxOffset = MANGADEX_MAX_OFFSET,
            ) { offset, limit ->
                val response = authorApi.getAuthors(
                    limit = limit,
                    offset = offset,
                    name = query,
                )
                OffsetPage(
                    items = response.data.map {
                        AuthorItem(
                            id = it.id,
                            name = it.attributes.name,
                            imageUrl = it.attributes.imageUrl,
                        )
                    },
                    total = response.total,
                )
            }
        },
    ).flow

    private fun pagingConfig() = PagingConfig(
        pageSize = PAGE_SIZE,
        initialLoadSize = PAGE_SIZE,
        prefetchDistance = PREFETCH_DISTANCE,
        enablePlaceholders = false,
    )

    private companion object {
        const val PAGE_SIZE = 20
        const val PREFETCH_DISTANCE = 6
        const val DESC = "desc"
    }
}