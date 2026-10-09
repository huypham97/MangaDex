package com.huypq.mangadex.core.designsystem

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import com.huypq.mangadex.R
import com.huypq.mangadex.core.common.AppError

/**
 * Represents validation error text and messages for form inputs and UI components.
 */
/**
 * Error message shown in the UI, kept either as a string resource or as ready-made text.
 */
@Immutable
sealed interface ErrorText {

    /**
     * Error backed by a string resource.
     *
     * @property resId the string resource to show.
     * @property formatArgs positional arguments substituted into the resource.
     */
    data class Res(
        @StringRes val resId: Int,
        val formatArgs: List<String> = emptyList(),
    ) : ErrorText

    /** Error whose text is already final, such as a message returned by the server. */
    data class Raw(val message: String) : ErrorText
}

/** Resolves this error to display text, reading a string resource when necessary. */
@Composable
fun ErrorText.asString(): String = when (this) {
    is ErrorText.Res -> if (formatArgs.isEmpty()) stringResource(resId) else stringResource(
        resId,
        *formatArgs.toTypedArray(),
    )

    is ErrorText.Raw -> message
}

/** Maps a typed [AppError] to the text that should be shown to the user. */
fun AppError.toErrorText(): ErrorText = when (this) {
    is AppError.Network -> ErrorText.Res(resId = R.string.error_network)
    is AppError.Timeout -> ErrorText.Res(resId = R.string.error_timeout)
    is AppError.InvalidCredentials -> ErrorText.Res(resId = R.string.error_invalid_credentials)
    is AppError.Unauthorized -> ErrorText.Res(resId = R.string.error_unauthorized)
    is AppError.SessionExpired -> ErrorText.Res(resId = R.string.error_session_expired)

    is AppError.ClientConfig -> message.asMessageOrNull()
        ?.let { ErrorText.Raw(it) }
        ?: ErrorText.Res(R.string.error_client_config)

    is AppError.Http -> errors.firstOrNull().asMessageOrNull()
        ?.let { ErrorText.Raw(it) }
        ?: ErrorText.Res(R.string.error_http, listOf(status.toString()))

    is AppError.Serialization -> ErrorText.Res(resId = R.string.error_serialization)
    is AppError.Unknown -> ErrorText.Res(resId = R.string.error_unknown)
}

/** Returns the string only when it actually carries visible text. */
private fun String?.asMessageOrNull(): String? = this?.takeIf { it.isNotBlank() }