package com.waka.comic.core.network

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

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

    @RequiresAuth
    @POST("manga/{id}/follow")
    suspend fun follow(@Path("id") mangaId: String): ResponseBody

    @RequiresAuth
    @DELETE("manga/{id}/follow")
    suspend fun unfollow(@Path("id") mangaId: String): ResponseBody
}