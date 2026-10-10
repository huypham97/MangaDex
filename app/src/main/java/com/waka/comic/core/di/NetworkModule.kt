package com.waka.comic.core.di

import com.waka.comic.BuildConfig
import com.waka.comic.core.auth.ClientConfig
import com.waka.comic.core.network.AuthInterceptor
import com.waka.comic.core.network.TokenAuthenticator
import com.waka.comic.core.network.WakaJson
import com.waka.comic.core.session.SessionStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Hai stack mạng tách biệt (ARCHITECTURE D6):
 *  - [ApiServer]: `api.mangadex.org`, có [AuthInterceptor] + [TokenAuthenticator], log mức BASIC (che Authorization).
 *  - [AuthServer]: `auth.mangadex.org`, không Authenticator, không log.
 * Client `image` (không bao giờ có token) sẽ được thêm cùng PBI hiển thị ảnh.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = WakaJson

    @Provides
    @Singleton
    fun provideClientConfig(): ClientConfig = ClientConfig(
        clientId = BuildConfig.OAUTH_CLIENT_ID,
        clientSecret = BuildConfig.OAUTH_CLIENT_SECRET,
    )

    @Provides
    @Singleton
    @ApiServer
    fun provideApiOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient {
        // BASIC (không BODY) kể cả debug; che Authorization.
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            redactHeader("Authorization")
        }
        return baseClientBuilder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .authenticator(tokenAuthenticator)
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(sessionStorage: SessionStorage): AuthInterceptor =
        AuthInterceptor(sessionStorage, apiHost = BuildConfig.BASE_URL.toHttpUrl().host)

    @Provides
    @Singleton
    @AuthServer
    fun provideAuthOkHttpClient(): OkHttpClient = baseClientBuilder().build() // cố ý không interceptor/log

    @Provides
    @Singleton
    @ApiServer
    fun provideApiRetrofit(@ApiServer client: OkHttpClient, json: Json): Retrofit =
        retrofit(BuildConfig.BASE_URL, client, json)

    @Provides
    @Singleton
    @AuthServer
    fun provideAuthRetrofit(@AuthServer client: OkHttpClient, json: Json): Retrofit =
        retrofit(BuildConfig.AUTH_BASE_URL, client, json)

    private fun baseClientBuilder() = OkHttpClient.Builder()
        .connectTimeout(BuildConfig.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(BuildConfig.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(BuildConfig.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)

    private fun retrofit(baseUrl: String, client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}
