package com.waka.comic.core.network

import com.waka.comic.core.network.dto.TagListResponseDto
import retrofit2.http.GET

/** `GET /manga/tag` (`security: []`): toàn bộ tag, không phân trang. */
interface TagApi {
    @GET("manga/tag")
    suspend fun getTags(): TagListResponseDto
}