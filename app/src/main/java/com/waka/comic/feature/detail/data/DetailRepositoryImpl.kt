package com.waka.comic.feature.detail.data

import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.safeApiCall
import com.waka.comic.core.network.MangaApi
import com.waka.comic.feature.detail.domain.model.MangaDetail
import com.waka.comic.feature.detail.domain.model.MangaStats
import com.waka.comic.feature.detail.domain.repository.DetailRepository
import javax.inject.Inject

class DetailRepositoryImpl @Inject constructor(
    private val api: MangaApi,
) : DetailRepository {

    override suspend fun getManga(mangaId: String): Resource<MangaDetail> =
        safeApiCall { api.getManga(mangaId).data.toDetail() }

    override suspend fun getStats(mangaId: String): Resource<MangaStats> = safeApiCall {
        // Thiếu mục của truyện này (truyện mới, chưa có thống kê) → coi như 0 theo dõi, chưa có điểm.
        api.getStatistics(mangaId).statistics[mangaId]?.toStats()
            ?: MangaStats(follows = 0, ratingAverage = null)
    }
}
