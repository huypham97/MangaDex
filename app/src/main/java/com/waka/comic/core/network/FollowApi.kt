package com.waka.comic.core.network

import com.waka.comic.core.network.dto.MangaListResponseDto
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Follow truyện; cả ba cần Bearer ([RequiresAuth]) và chỉ được gọi khi đã đăng nhập.
 * Body không dùng → [ResponseBody].
 */
interface FollowApi {

    /**
     * `GET /user/follows/manga/{id}`: 200 = đang follow, 404 = KHÔNG follow (không phải lỗi).
     * Trả [Response] để đọc mã HTTP; Retrofit không ném `HttpException` cho kiểu này nên repository
     * tự xử lý 401/429/... (phase 2).
     */
    @RequiresAuth
    @GET("user/follows/manga/{id}")
    suspend fun isFollowing(@Path("id") mangaId: String): Response<ResponseBody>

    /**
     * `GET /user/follows/manga`: danh sách truyện đang theo dõi (Tủ truyện). `limit` tối đa 100. API KHÔNG có `order`
     * và KHÔNG có `contentRating` (lọc phía client). Cùng schema `MangaList` với `/manga`.
     */
    @RequiresAuth
    @GET("user/follows/manga")
    suspend fun getFollowedManga(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int = 0,
        @Query("includes[]") includes: List<String> = CoverAndAuthor,
    ): MangaListResponseDto

    @RequiresAuth
    @POST("manga/{id}/follow")
    suspend fun follow(@Path("id") mangaId: String): ResponseBody

    @RequiresAuth
    @DELETE("manga/{id}/follow")
    suspend fun unfollow(@Path("id") mangaId: String): ResponseBody
}