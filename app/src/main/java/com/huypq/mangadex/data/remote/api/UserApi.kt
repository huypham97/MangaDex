package com.huypq.mangadex.data.remote.api

import com.huypq.mangadex.core.network.RequiresAuth
import com.huypq.mangadex.core.network.dto.EntityResponseDto
import com.huypq.mangadex.data.remote.dto.UserDto
import retrofit2.http.GET

/**
 * MangaDex endpoints for the signed-in user. Every method is annotated with [RequiresAuth] so
 * [com.huypq.mangadex.core.network.AuthInterceptor] attaches the bearer token.
 */
interface UserApi {

    /** `GET /user/me`: the profile of the user the current token belongs to. */
    @RequiresAuth
    @GET("user/me")
    suspend fun getMe(): EntityResponseDto<UserDto>
}