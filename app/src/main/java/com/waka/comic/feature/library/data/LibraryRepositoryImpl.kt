package com.waka.comic.feature.library.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.waka.comic.core.database.ReadingHistoryDao
import com.waka.comic.core.model.ContentRating
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.core.network.FollowApi
import com.waka.comic.core.network.MangaApi
import com.waka.comic.core.network.dto.toListItem
import com.waka.comic.core.paging.OffsetPage
import com.waka.comic.core.paging.OffsetPagingSource
import com.waka.comic.feature.browse.data.MANGADEX_MAX_OFFSET
import com.waka.comic.feature.library.domain.model.ReadingItem
import com.waka.comic.feature.library.domain.repository.LibraryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapLatest
import java.util.concurrent.CancellationException
import javax.inject.Inject

class LibraryRepositoryImpl @Inject constructor(
    private val followApi: FollowApi,
    private val mangaApi: MangaApi,
    private val readingHistoryDao: ReadingHistoryDao,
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

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeReading(userId: String): Flow<List<ReadingItem>> {
        val cache = HashMap<String, MangaListItem>()
        return readingHistoryDao.observeReadingProgress(userId, READING_LIMIT).mapLatest { rows ->
            if (rows.isEmpty()) return@mapLatest emptyList()
            val missing = rows.map { it.mangaId }.filter { it !in cache }
            var fetched = true
            if (missing.isNotEmpty()) {
                try {
                    mangaApi.getMangaList(
                        limit = missing.size,
                        ids = missing,
                    ).data.forEach { dto -> cache[dto.id] = dto.toListItem() }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    fetched = false
                }
            }
            rows.mapNotNull { row ->
                val manga = cache[row.mangaId]
                // API trả thành công mà thiếu id = bị lọc rating/đã xoá → ẩn. API lỗi → giữ dòng dự phòng.
                if (manga == null && fetched) return@mapNotNull null
                if (manga != null && !manga.isVisible()) return@mapNotNull null
                ReadingItem(
                    mangaId = row.mangaId,
                    manga = manga,
                    readCount = row.readCount,
                    totalChapters = manga?.lastChapter.toChapterTotal(),
                    currentChapter = row.lastChapterNumber,
                )
            }
        }
    }

    override suspend fun removeFromReading(userId: String, mangaIds: List<String>) {
        readingHistoryDao.deleteByManga(userId, mangaIds)
    }

    /**
     * `erotica`/`pornographic` bị ẩn
     */
    private fun MangaListItem.isVisible(): Boolean =
        contentRating != ContentRating.EROTICA && contentRating != ContentRating.PORNOGRAPHIC

    /** "120" / "12.5" → 120 / 12; null, rỗng, không phải số hoặc ≤ 0 → null (UI chỉ hiện "Đang đọc: Chương x", D3). */
    private fun String?.toChapterTotal(): Int? =
        this?.trim()?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 1.0 }?.toInt()

    private companion object {
        const val READING_LIMIT = 20
        const val PAGE_SIZE = 20
        const val PREFETCH_DISTANCE = 6
    }
}
