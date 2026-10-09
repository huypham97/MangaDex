package com.huypq.mangadex.core.network

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier

/**
 * Identity of the client that talks to the MangaDex REST API (`api.mangadex.org`).
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class Api

/**
 * Identity of the client that talks to the Keycloak token endpoint only.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthServer

/**
 * Identity of the client that loads cover art and chapter pages.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class Image

object NetworkTimeouts {
    const val CONNECT = 15L
    const val READ = 30L
    const val WRITE = 30L
    const val CALL = 60L
}

fun OkHttpClient.Builder.mangaDexDefaults(): OkHttpClient.Builder = apply {
    connectTimeout(NetworkTimeouts.CONNECT, TimeUnit.SECONDS)
    readTimeout(NetworkTimeouts.READ, TimeUnit.SECONDS)
    writeTimeout(NetworkTimeouts.WRITE, TimeUnit.SECONDS)
    callTimeout(NetworkTimeouts.CALL, TimeUnit.SECONDS)
    retryOnConnectionFailure(true)
}