package com.waka.comic.core.auth

import com.waka.comic.core.network.dto.TokenResponseDto
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

/**
 * Token endpoint của Auth Server (Keycloak), `application/x-www-form-urlencoded` – KHÔNG gửi JSON.
 * Base URL (`BuildConfig.AUTH_BASE_URL`) đã gồm `.../realms/mangadex/protocol/openid-connect/`.
 * Không nằm trong api.yaml; nguồn: tài liệu Personal Client của MangaDex + PBI v6.
 * Không có `@RequiresAuth` và dùng OkHttpClient riêng nên không bao giờ gắn Bearer/log body.
 */
interface AuthServerApi {

    @FormUrlEncoded
    @POST("token")
    suspend fun passwordGrant(
        @Field("grant_type") grantType: String,
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String,
        @Field("username") username: String,
        @Field("password") password: String,
    ): TokenResponseDto

    @FormUrlEncoded
    @POST("token")
    suspend fun refreshGrant(
        @Field("grant_type") grantType: String,
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String,
        @Field("refresh_token") refreshToken: String,
    ): TokenResponseDto
}
