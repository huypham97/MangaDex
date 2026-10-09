package com.huypq.mangadex.core.auth.password

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

/**
 * Retrofit definition of the Auth Server's token endpoint. Both calls hit the same URL and differ
 * only in the `grant_type` form field.
 */
interface AuthTokenApi {

    /** `grant_type=password`: the only way to start a session for a Personal Client. */
    @FormUrlEncoded
    @POST("token")
    suspend fun login(
        @Field("grant_type") grantType: String,
        @Field("username") username: String,
        @Field("password") password: String,
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String,
    ): TokenResponseDto

    /** `grant_type=refresh_token`: exchanges a valid refresh token for a new pair. */
    @FormUrlEncoded
    @POST("token")
    suspend fun refresh(
        @Field("grant_type") grantType: String,
        @Field("refresh_token") refreshToken: String,
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String,
    ): TokenResponseDto
}
