package com.waka.comic.feature.library.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.waka.comic.core.model.ContentRating
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.core.network.FollowApi
import com.waka.comic.core.network.dto.toListItem
import com.waka.comic.core.paging.OffsetPage
import com.waka.comic.core.paging.OffsetPagingSource
import com.waka.comic.feature.browse.data.MANGADEX_MAX_OFFSET
import com.waka.comic.feature.library.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LibraryRepositoryImpl @Inject constructor(
    private val followApi: FollowApi,
) : LibraryRepository {

    override fun getFollowing(): Flow<PagingData<MangaListItem>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE,
            prefetchDistance = PREFETCH_DISTANCE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = {
            OffsetPagingSource(
                idOf = { it.id },
                maxOffset = MANGADEX_MAX_OFFSET,
            ) { offset, limit ->
                val response = followApi.getFollowedManga(limit = limit, offset = offset)
                OffsetPage(
                    response.data.map { it.toListItem() }.filter { it.isVisible() },
                    response.total
                )
            }
        },
    ).flow

    /**
     * `erotica`/`pornographic` bị ẩn
     */
    private fun MangaListItem.isVisible(): Boolean =
        contentRating != ContentRating.EROTICA && contentRating != ContentRating.PORNOGRAPHIC

    private companion object {
        const val PAGE_SIZE = 20
        const val PREFETCH_DISTANCE = 6
    }
}
