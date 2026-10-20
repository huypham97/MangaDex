package com.waka.comic.feature.browse.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.pickLocalized
import com.waka.comic.core.common.safeApiCall
import com.waka.comic.core.config.CatalogConfig
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.core.model.Tag
import com.waka.comic.core.network.MangaApi
import com.waka.comic.core.network.StatisticsApi
import com.waka.comic.core.network.TagApi
import com.waka.comic.core.network.dto.toListItem
import com.waka.comic.core.paging.OffsetPage
import com.waka.comic.core.paging.OffsetPagingSource
import com.waka.comic.feature.browse.domain.model.BrowseCategory
import com.waka.comic.feature.browse.domain.model.BrowseQuery
import com.waka.comic.feature.browse.domain.repository.BrowseRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

const val MANGADEX_MAX_OFFSET: Int = 10_000

/** API public (`security: []`), dùng được khi chưa đăng nhập (B09-20). `contentRating` luôn `safe,suggestive` (B09-22). */
class BrowseRepositoryImpl @Inject constructor(
    private val mangaApi: MangaApi,
    private val tagApi: TagApi,
    private val statisticsApi: StatisticsApi,
) : BrowseRepository {

    override fun getMangaPage(query: BrowseQuery): Flow<PagingData<MangaListItem>> = Pager(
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
                val response = fetch(query, offset, limit)
                OffsetPage(withStatistics(response.data.map { it.toListItem() }), response.total)
            }
        }
    ).flow

    /**
     * Gắn lượt theo dõi và điểm đánh giá bằng MỘT lần gọi batch cho cả trang. Lỗi (mạng/401/429/5xx) hoặc thiếu mục
     * → để null, không làm hỏng trang (chỉ ẩn số liệu). `CancellationException` luôn ném lại.
     */
    private suspend fun withStatistics(items: List<MangaListItem>): List<MangaListItem> {
        if (items.isEmpty()) return items
        return try {
            val stats = statisticsApi.getStatisticsBatch(items.map { it.id }).statistics
            items.map { item ->
                val s = stats[item.id] ?: return@map item
                item.copy(follows = s.follows, ratingAverage = s.rating.average)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            items
        }
    }

    private suspend fun fetch(query: BrowseQuery, offset: Int, limit: Int) = when (query.category) {
        BrowseCategory.LATEST -> mangaApi.getMangaList(
            limit = limit,
            offset = offset,
            orderLatestUploadedChapter = DESC,
            hasAvailableChapters = CatalogConfig.hasAvailableChaptersParam,
        )

        BrowseCategory.COMPLETED -> mangaApi.getMangaList(
            limit = limit,
            offset = offset,
            status = listOf("completed"),
            orderLatestUploadedChapter = DESC,
            hasAvailableChapters = CatalogConfig.hasAvailableChaptersParam,
        )

        BrowseCategory.RECOMMENDED -> mangaApi.getMangaList(
            limit = limit,
            offset = offset,
            status = query.status?.let { listOf(it.apiValue) },
            includedTags = query.tagId?.let { listOf(it) },
            orderLatestUploadedChapter = DESC,
            hasAvailableChapters = CatalogConfig.hasAvailableChaptersParam,
        )
    }

    override suspend fun getGenreTags(): Resource<List<Tag>> = safeApiCall {
        tagApi.getTags().data
            .filter { it.attributes.group == GENRE_GROUP }
            .mapNotNull { tag ->
                tag.attributes.name.pickLocalized().takeIf { it.isNotBlank() }
                    ?.let { Tag(tag.id, it) }
            }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    }

    companion object {
        const val PAGE_SIZE = 20
        const val PREFETCH_DISTANCE = 6
        const val DESC = "desc"
        const val GENRE_GROUP = "genre"
    }
}