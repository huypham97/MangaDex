package com.huypq.mangadex.core.di

import com.huypq.mangadex.BuildConfig
import com.huypq.mangadex.core.auth.ClientConfig
import com.huypq.mangadex.core.auth.password.AuthTokenApi
import com.huypq.mangadex.core.network.AUTHORIZATION_HEADER
import com.huypq.mangadex.core.network.Api
import com.huypq.mangadex.core.network.AuthInterceptor
import com.huypq.mangadex.core.network.AuthServer
import com.huypq.mangadex.core.network.Image
import com.huypq.mangadex.core.network.TokenAuthenticator
import com.huypq.mangadex.core.network.mangaDexDefaults
import com.huypq.mangadex.data.remote.api.UserApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

/**
 * Hilt providers for the network stack: a shared [Json] instance and three qualified
 * [OkHttpClient]s (API, Auth Server, and image loading) with their Retrofit services and APIs.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /** Lenient JSON: unknown keys are ignored, nulls are omitted, and bad values coerced. */
    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    /** Shared client with the app's default timeouts; the qualified clients derive from it. */
    @Provides
    @Singleton
    fun provideBaseOkHttpClient(): OkHttpClient = OkHttpClient.Builder().mangaDexDefaults().build()

    /** Client for `api.mangadex.org`: attaches the token, retries 401s, logs in debug builds. */
    @Provides
    @Singleton
    @Api
    fun provideApiOkHttpClient(
        base: OkHttpClient,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient = base.newBuilder()
        .addInterceptor(authInterceptor)
        .authenticator(tokenAuthenticator)
        .addInterceptor(
            loggingInterceptor(
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                },
                redactAuthorization = true,
            ),
        )
        .build()

    /** Client for the token endpoint: no Authorization header and no automatic retries. */
    @Provides
    @Singleton
    @AuthServer
    fun provideAuthServerOkHttpClient(base: OkHttpClient): OkHttpClient = base.newBuilder()
        .retryOnConnectionFailure(false)
        .build()

    /** Client for cover art and chapter pages; only logging is added. */
    @Provides
    @Singleton
    @Image
    fun provideImageOkHttpClient(base: OkHttpClient): OkHttpClient = base.newBuilder()
        .addInterceptor(
            loggingInterceptor(
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                },
            ),
        )
        .build()

    /** Retrofit pointed at the MangaDex API base URL. */
    @Provides
    @Singleton
    @Api
    fun provideApiRetrofit(
        @Api client: OkHttpClient,
        json: Json,
        clientConfig: ClientConfig,
    ): Retrofit = retrofit(client = client, json = json, baseUrl = clientConfig.apiBaseUrl)

    /** Retrofit pointed at the Auth Server base URL. */
    @Provides
    @Singleton
    @AuthServer
    fun provideAuthServerRetrofit(
        @AuthServer client: OkHttpClient,
        json: Json,
        clientConfig: ClientConfig,
    ): Retrofit = retrofit(client = client, json = json, baseUrl = clientConfig.authBaseUrl)

    /** Retrofit implementation of the MangaDex user endpoints. */
    @Provides
    @Singleton
    fun provideUserApi(@Api retrofit: Retrofit): UserApi = retrofit.create(UserApi::class.java)

    /** Retrofit implementation of the Auth Server token endpoint. */
    @Provides
    @Singleton
    @AuthServer
    fun provideAuthTokenApi(@AuthServer retrofit: Retrofit): AuthTokenApi =
        retrofit.create(AuthTokenApi::class.java)

    /** Builds a logger, optionally redacting the Authorization header from its output. */
    private fun loggingInterceptor(
        level: HttpLoggingInterceptor.Level,
        redactAuthorization: Boolean = false,
    ): HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
        this.level = level
        if (redactAuthorization) {
            redactHeader(AUTHORIZATION_HEADER)
        }
    }

    /** Builds a Retrofit instance that decodes JSON with kotlinx.serialization. */
    private fun retrofit(client: OkHttpClient, json: Json, baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory(CONTENT_TYPE_JSON.toMediaType()))
            .build()

    private const val CONTENT_TYPE_JSON = "application/json"
}
