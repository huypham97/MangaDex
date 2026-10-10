package com.waka.comic.testutil

import com.waka.comic.core.auth.AuthProvider
import com.waka.comic.core.auth.AuthServerApi
import com.waka.comic.core.auth.ClientConfig
import com.waka.comic.core.auth.PasswordGrantAuthProvider
import com.waka.comic.core.network.AuthInterceptor
import com.waka.comic.core.network.RequiresAuth
import com.waka.comic.core.network.TokenAuthenticator
import com.waka.comic.core.network.WakaJson
import com.waka.comic.core.session.SessionManager
import com.waka.comic.core.session.SessionStorage
import com.waka.comic.feature.auth.data.AuthApi
import dagger.Lazy
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

/** API giả để kiểm tra Bearer: `protectedCall` cần token, `publicCall` thì không. */
interface TestApi {
    @RequiresAuth
    @GET("protected")
    suspend fun protectedCall(): Response<ResponseBody>

    @GET("public")
    suspend fun publicCall(): Response<ResponseBody>
}

/**
 * Dựng hai stack mạng giống production (ApiServer: AuthInterceptor + TokenAuthenticator; AuthServer: client trần)
 * trỏ vào cùng một MockWebServer: API ở `/`, token endpoint ở `/auth/token`.
 */
object TestNetwork {

    class Stack(
        val client: OkHttpClient,
        val authApi: AuthApi,
        val testApi: TestApi,
        val provider: AuthProvider,
    )

    fun create(
        baseUrl: HttpUrl,
        storage: SessionStorage,
        sessionManager: Lazy<SessionManager>,
        config: ClientConfig = ClientConfig(FakeMangaDex.CLIENT_ID, FakeMangaDex.CLIENT_SECRET),
    ): Stack {
        val factory = WakaJson.asConverterFactory("application/json".toMediaType())

        val authRetrofit = Retrofit.Builder()
            .baseUrl(baseUrl.newBuilder().addPathSegment("auth").addPathSegment("").build())
            .client(OkHttpClient())
            .addConverterFactory(factory)
            .build()
        val provider = PasswordGrantAuthProvider(authRetrofit.create(AuthServerApi::class.java), config)

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(storage, apiHost = baseUrl.host))
            .authenticator(TokenAuthenticator(storage, provider, sessionManager))
            .build()
        val apiRetrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(factory)
            .build()
        return Stack(
            client = client,
            authApi = apiRetrofit.create(AuthApi::class.java),
            testApi = apiRetrofit.create(TestApi::class.java),
            provider = provider,
        )
    }
}
