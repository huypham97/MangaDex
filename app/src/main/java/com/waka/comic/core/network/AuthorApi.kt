package com.waka.comic.core.network

import com.waka.comic.core.network.dto.AuthorListResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/** `GET /author`: `limit` tối đa 100. Tham số null thì không gửi. */
interface AuthorApi {
    @GET("author")
    suspend fun getAuthors(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int = 0,
        @Query("name") name: String? = null,
        @Query("order[name]") orderName: String? = null,
    ): AuthorListResponseDto
}
