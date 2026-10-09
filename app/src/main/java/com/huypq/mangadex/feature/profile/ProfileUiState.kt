package com.huypq.mangadex.feature.profile

import androidx.compose.runtime.Immutable
import com.huypq.mangadex.core.designsystem.ErrorText

/**
 * State of the profile tab.
 *
 * @property username loaded username, or `null` while it is still unknown.
 * @property isLoading whether the profile request is running.
 * @property error error to show instead of the account, or `null`.
 * @property isLogoutDialogVisible whether the sign-out confirmation dialog is open.
 * @property isLoggingOut whether a sign-out request is running.
 */
@Immutable
data class ProfileUiState(
    val username: String? = null,
    val isLoading: Boolean = false,
    val error: ErrorText? = null,
    val isLogoutDialogVisible: Boolean = false,
    val isLoggingOut: Boolean = false,
) {
    /** First letter of the username, used as the avatar text. */
    val initial: String? get() = initialOf(username)

    /** Sign-out stays enabled except while a sign-out is already running. */
    val isLoggedEnabled: Boolean get() = !isLoggingOut
}

/** First character of [username] in upper case, or `null` when there is no name. */
private fun initialOf(username: String?): String? {
    val name = username?.trim().orEmpty()
    if (name.isEmpty()) return null
    return name.substring(0, name.offsetByCodePoints(0, 1)).uppercase()
}
