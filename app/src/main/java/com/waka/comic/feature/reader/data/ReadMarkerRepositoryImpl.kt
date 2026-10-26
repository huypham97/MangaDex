package com.waka.comic.feature.reader.data

import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.safeApiCall
import com.waka.comic.core.network.MangaApi
import com.waka.comic.core.network.dto.ChapterReadRequest
import com.waka.comic.feature.reader.domain.repository.ReadMarkerRepository
import javax.inject.Inject

class ReadMarkerRepositoryImpl @Inject constructor(
    private val api: MangaApi,
) : ReadMarkerRepository {

    override suspend fun markRead(
        mangaId: String,
        chapterId: String,
    ): Resource<Unit> = safeApiCall {
        api.markChapterRead(mangaId, ChapterReadRequest(listOf(chapterId))).close()
    }
}