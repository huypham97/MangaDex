package com.waka.comic.feature.home.data

import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.safeApiCall
import com.waka.comic.core.database.ReadingHistoryDao
import com.waka.comic.core.model.Manga
import com.waka.comic.core.network.MangaApi
import com.waka.comic.core.network.dto.toDomain
import com.waka.comic.feature.home.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Mọi API ở đây là public (`security: []`), dùng được cả khi chưa đăng nhập. */
class HomeRepositoryImpl @Inject constructor(
    private val api: MangaApi,
    private val readingHistoryDao: ReadingHistoryDao,
) : HomeRepository {

    override suspend fun getBanners(createdAtSinceUtc: String, limit: Int): Resource<List<Manga>> =
        safeApiCall {
            api.getMangaList(
                limit = limit,
                createdAtSince = createdAtSinceUtc,
                orderFollowedCount = DESC
            )
                .data.map { it.toDomain() }
        }

    override suspend fun getLatest(limit: Int): Resource<List<Manga>> = safeApiCall {
        api.getMangaList(
            limit = limit,
            orderLatestUploadedChapter = DESC
        ).data.map { it.toDomain() }
    }

    override suspend fun getCompleted(limit: Int): Resource<List<Manga>> = safeApiCall {
        api.getMangaList(
            limit = limit,
            status = listOf("completed"),
            orderLatestUploadedChapter = DESC
        )
            .data.map { it.toDomain() }
    }

    override suspend fun getRecommended(limit: Int): Resource<List<Manga>> = safeApiCall {
        api.getMangaList(limit = limit, orderRating = DESC).data.map { it.toDomain() }
    }

    override suspend fun getRecent(
        userId: String,
        limit: Int,
    ): Resource<List<Manga>> = safeApiCall {
        fetchByIds(readingHistoryDao.recentMangaIds(userId, limit))
    }

    override fun observeRecentMangaIds(
        userId: String,
        limit: Int
    ): Flow<List<String>> = readingHistoryDao.observeRecentMangaIds(userId, limit)

    override suspend fun getMangaByIds(ids: List<String>): Resource<List<Manga>> = safeApiCall {
        fetchByIds(ids)
    }

    private suspend fun fetchByIds(ids: List<String>): List<Manga> {
        if (ids.isEmpty()) return emptyList() // không gọi `ids[]` rỗng
        // API không đảm bảo thứ tự theo `ids[]` → sắp lại theo thứ tự xem gần nhất.
        val byId = api.getMangaList(limit = ids.size, ids = ids).data.associateBy { it.id }
        return ids.mapNotNull { byId[it]?.toDomain() }
    }

    private companion object {
        const val DESC = "desc"
    }
}
