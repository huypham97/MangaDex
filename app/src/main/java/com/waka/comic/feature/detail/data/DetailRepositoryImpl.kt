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
        api.getStatistics(mangaId).statistics[mangaId]?.toStats()
            ?: MangaStats(follows = 0, ratingAverage = null)
    }

    override suspend fun getChapterCount(mangaId: String): Resource<Int> = safeApiCall {
        var total = 0
        for (languages in LANGUAGE_FALLBACK) {
            total = api.getFeed(mangaId, translatedLanguage = languages).total
            if (total > 0) break
        }
        total
    }

    private companion object {
        /** vi → en → mọi ngôn ngữ. */
        val LANGUAGE_FALLBACK: List<List<String>?> = listOf(listOf("vi"), listOf("en"), null)
    }
}