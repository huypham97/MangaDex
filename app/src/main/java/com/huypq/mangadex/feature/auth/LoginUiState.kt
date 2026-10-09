package com.huypq.mangadex.feature.auth

import com.huypq.mangadex.core.designsystem.ErrorText

/**
 * State of the login form.
 *
 * @property username text typed in the username field.
 * @property password text typed in the password field.
 * @property isPasswordVisible whether the password is shown in clear text.
 * @property error validation or server error to display, or `null` when there is none.
 * @property isLoading whether a sign-in request is in flight.
 */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val error: ErrorText? = null,
    val isLoading: Boolean = false,
) {

    override fun toString(): String =
        "LoginUiState(username=$username, password=${if (password.isEmpty()) "<empty>" else MASK}, " +
                "isPasswordVisible=$isPasswordVisible, error=$error, isLoading=$isLoading)"

    /** True when both fields are filled and no request is running. */
    val isSubmitEnabled: Boolean
        get() = !isLoading && username.isNotEmpty() && password.isNotEmpty()

    private companion object {
        /** Replacement shown instead of the password so it never reaches logs. */
        const val MASK = "***"
    }
}