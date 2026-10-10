package com.waka.comic.core.di

import javax.inject.Qualifier

/** OkHttpClient/Retrofit cho `api.mangadex.org` (có AuthInterceptor + TokenAuthenticator). */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiServer

/**
 * OkHttpClient/Retrofit cho `auth.mangadex.org` (token endpoint): KHÔNG có Authenticator/Bearer và KHÔNG log,
 * vì body chứa mật khẩu và `client_secret` (ARCHITECTURE D6).
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthServer
