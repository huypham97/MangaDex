package com.waka.comic.feature.auth.data

import com.waka.comic.core.network.RequiresAuth
import com.waka.comic.core.network.dto.UserMeResponseDto
import retrofit2.http.GET

/** Endpoint của `api.mangadex.org` thuộc feature auth. Đăng nhập/refresh nằm ở `core/auth/AuthServerApi`. */
interface AuthApi {

    @RequiresAuth
    @GET("user/me")
    suspend fun me(): UserMeResponseDto
}
