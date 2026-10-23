package com.waka.comic.feature.author.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.pickLocalized
import com.waka.comic.core.common.safeApiCall
import com.waka.comic.core.config.CatalogConfig
import com.waka.comic.core.network.AuthorApi
import com.waka.comic.core.network.MangaApi
import com.waka.comic.core.network.dto.toListItem
import com.waka.comic.core.paging.OffsetPage
import com.waka.comic.core.paging.OffsetPagingSource
import com.waka.comic.feature.author.domain.model.AuthorProfile
import com.waka.comic.feature.author.domain.model.AuthorWorks
import com.waka.comic.feature.author.domain.repository.AuthorRepository
import com.waka.comic.feature.browse.data.MANGADEX_MAX_OFFSET
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class AuthorRepositoryImpl @Inject constructor(
    private val authorApi: AuthorApi,
    private val mangaApi: MangaApi,
) : AuthorRepository {

    override suspend fun getAuthor(id: String): Resource<AuthorProfile> = safeApiCall {
        val dto = authorApi.getAuthor(id).data
        AuthorProfile(
            id = dto.id,
            name = dto.attributes.name,
            imageUrl = dto.attributes.imageUrl?.takeIf { it.isNotBlank() },
            biography = dto.attributes.biography.pickLocalized().takeIf { it.isNotBlank() },
        )
    }

    override fun getWorks(authorId: String): AuthorWorks {
        val total = MutableStateFlow<Int?>(null)
        val items = Pager(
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
                    val response = mangaApi.getMangaList(
                        limit = limit,
                        offset = offset,
                        authorOrArtist = authorId,
                        hasAvailableChapters = CatalogConfig.hasAvailableChaptersParam,
                    )
                    total.value = response.total
                    OffsetPage(response.data.map { it.toListItem() }, response.total)
                }
            }
        ).flow
        return AuthorWorks(items, total.asStateFlow())
    }

    private companion object {
        const val PAGE_SIZE = 20
        const val PREFETCH_DISTANCE = 6
    }
}
