package com.huypq.mangadex.core.common

import kotlinx.serialization.SerializationException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Typed, UI-agnostic failure modes produced by the network and data layers. */
sealed interface AppError {
    /** No connectivity or the host could not be reached. Safe to retry. */
    data class Network(val cause: Throwable? = null) : AppError

    /** The request exceeded the client timeout. Safe to retry. */
    data class Timeout(val cause: Throwable? = null) : AppError

    /**
     * The Auth Server rejected the credentials (wrong username/password, or an account that is not
     * the owner of the configured Personal Client).
     */
    data class InvalidCredentials(val message: String? = null) : AppError

    /**
     * `client_id` / `client_secret` are missing or wrong.
     *
     * @param message the server's own explanation when there is one; `null` means the UI must fall
     *                back to its localized "app is not configured" string.
     */
    data class ClientConfig(val message: String? = null) : AppError

    /** 401 on an endpoint that requires a token, and no usable token was available. */
    data object Unauthorized : AppError

    /** The refresh token was rejected outright; the session is over and the user must sign in again. */
    data object SessionExpired : AppError

    /**
     * Any other non-2xx response.
     *
     * @param status HTTP status code.
     * @param errors Human-readable messages: `errors[].detail` from the MangaDex API, or
     *               `error_description` from the Auth Server (the two have different shapes).
     */
    data class Http(val status: Int, val errors: List<String> = emptyList()) : AppError

    /** The response body did not match the expected schema. */
    data class Serialization(val cause: Throwable? = null) : AppError

    /** Anything not covered above. Carries the original throwable for logging. */
    data class Unknown(val cause: Throwable? = null) : AppError
}

/** Maps an arbitrary [Throwable] to the closest [AppError]. */
fun Throwable.toAppError(): AppError = when (this) {
    is SocketTimeoutException -> AppError.Timeout(this)
    is UnknownHostException -> AppError.Network(this)
    is IOException -> AppError.Network(this)
    is SerializationException -> AppError.Serialization(this)
    else -> AppError.Unknown(this)
}
