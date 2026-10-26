package com.waka.comic.feature.reader.data

import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.safeApiCall
import com.waka.comic.core.model.Chapter
import com.waka.comic.core.network.MangaApi
import com.waka.comic.core.network.dto.toDomain
import com.waka.comic.feature.reader.domain.model.AtHomeServer
import com.waka.comic.feature.reader.domain.repository.ReaderRepository
import javax.inject.Inject

class ReaderRepositoryImpl @Inject constructor(
    private val api: MangaApi,
) : ReaderRepository {

    override suspend fun getAtHomeServer(chapterId: String): Resource<AtHomeServer> = safeApiCall {
        val response = api.getAtHomeServer(chapterId)
        AtHomeServer(
            baseUrl = response.baseUrl,
            hash = response.chapter.hash,
            data = response.chapter.data,
            dataServer = response.chapter.dataServer,
        )
    }

    override suspend fun getChapter(chapterId: String): Resource<Chapter> =
        safeApiCall { api.getChapter(chapterId).data.toDomain() }

    override suspend fun getReadChapterIds(mangaId: String): Resource<List<String>> =
        safeApiCall { api.getReadMarkers(mangaId).data }

    override suspend fun getChapterFeed(
        mangaId: String,
        language: String?
    ): Resource<List<Chapter>> = safeApiCall {
        val chapters = mutableListOf<Chapter>()
        var offset = 0
        var pages = 0
        do {
            val response = api.getFeed(
                id = mangaId,
                limit = PAGE_SIZE,
                offset = offset,
                translatedLanguage = language?.let { listOf(it) },
                orderChapter = ASC,
                includeUnavailable = EXCLUDE_UNAVAILABLE,
            )
            chapters += response.data.map { it.toDomain() }
            offset += response.data.size
            pages++
        } while (response.data.isNotEmpty() && offset < response.total && pages < MAX_PAGES)
        chapters
    }

    private companion object {
        const val PAGE_SIZE = 500
        const val MAX_PAGES = 10
        const val ASC = "asc"
        const val EXCLUDE_UNAVAILABLE = "0"
    }
}