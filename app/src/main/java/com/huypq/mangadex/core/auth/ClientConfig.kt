package com.huypq.mangadex.core.auth

import com.huypq.mangadex.BuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Read-only access to the endpoints and OAuth client credentials baked into the build.
 * The credentials come from the user's own MangaDex "Personal Client".
 */
interface ClientConfig {
    /** Base URL of the MangaDex REST API. */
    val apiBaseUrl: String

    /** Base URL of the Auth Server (Keycloak) token endpoint. */
    val authBaseUrl: String

    /** OAuth client id of the configured Personal Client. */
    val clientId: String

    /** OAuth client secret of the configured Personal Client. */
    val clientSecret: String

    /** True only when both [clientId] and [clientSecret] are present. */
    val isConfigured: Boolean
        get() = clientId.isNotBlank() && clientSecret.isNotBlank()

    /** Host of [apiBaseUrl], or an empty string when the URL cannot be parsed. */
    val apiHost: String
        get() = apiBaseUrl.toHttpUrlOrNull()?.host.orEmpty()
}

/** [ClientConfig] backed by the constants generated in [BuildConfig]. */
@Singleton
class BuildConfigClientConfig @Inject constructor() : ClientConfig {
    override val apiBaseUrl: String = BuildConfig.API_BASE_URL
    override val authBaseUrl: String = BuildConfig.AUTH_BASE_URL
    override val clientId: String = BuildConfig.CLIENT_ID
    override val clientSecret: String = BuildConfig.CLIENT_SECRET

    /** Masks [clientSecret] so it can never leak into a log or crash report. */
    override fun toString(): String =
        "BuildConfigClientConfig(apiBaseUrl=$apiBaseUrl, authBaseUrl=$authBaseUrl, " +
                "clientId=$clientId, clientSecret=***)"
}