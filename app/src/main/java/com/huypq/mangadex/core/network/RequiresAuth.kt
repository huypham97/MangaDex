package com.huypq.mangadex.core.network

import okhttp3.Request
import retrofit2.Invocation

/**
 * Marks a Retrofit method as needing a bearer token. [AuthInterceptor] reads this annotation to
 * decide whether to attach the Authorization header.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequiresAuth

/** Name of the header that carries the bearer token. */
const val AUTHORIZATION_HEADER = "Authorization"

/** Prefix placed before the access token in the Authorization header. */
const val BEARER_PREFIX = "Bearer "

/** True when the Retrofit method that produced this request is annotated with [RequiresAuth]. */
fun Request.requiresAuth(): Boolean = tag(Invocation::class.java)
    ?.method()
    ?.isAnnotationPresent(RequiresAuth::class.java) == true
