package com.waka.comic.feature.auth

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.waka.comic.R
import com.waka.comic.core.common.AppError
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.feature.auth.domain.usecase.LoginFieldError
import com.waka.comic.feature.auth.presentation.login.LoginScreen
import com.waka.comic.feature.auth.presentation.login.LoginTestTags
import com.waka.comic.feature.auth.presentation.login.LoginUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextEquals

class LoginScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private fun string(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private var submitCount = 0

    private fun show(initial: LoginUiState, onChange: (LoginUiState) -> LoginUiState = { it }) {
        rule.setContent {
            var state by remember { mutableStateOf(initial) }
            WakaTheme {
                LoginScreen(
                    state = state,
                    onUsernameChange = { state = onChange(state.copy(username = it)) },
                    onPasswordChange = { state = onChange(state.copy(password = it)) },
                    onTogglePasswordVisibility = { state = state.copy(isPasswordVisible = !state.isPasswordVisible) },
                    onClearUsername = { state = state.copy(username = "") },
                    onSubmit = { submitCount++ },
                    onClose = {},
                )
            }
        }
    }

    @Test
    fun showsFieldsAndDisabledButtonWhenEmpty() {
        show(LoginUiState())

        rule.onNodeWithTag(LoginTestTags.Username).assertIsDisplayed()
        rule.onNodeWithTag(LoginTestTags.Password).assertIsDisplayed()
        rule.onNodeWithTag(LoginTestTags.Submit).assertIsDisplayed().assertIsNotEnabled()
    }

    @Test
    fun typingUsernameEnablesButtonAndClickSubmits() {
        show(LoginUiState())

        rule.onNodeWithTag(LoginTestTags.Username).performTextInput("alice")
        rule.onNodeWithTag(LoginTestTags.Submit).assertIsEnabled().performClick()

        assertEquals(1, submitCount)
    }

    @Test
    fun emptyPasswordShowsValidationMessage() {
        show(LoginUiState(username = "alice", fieldError = LoginFieldError.PasswordEmpty))

        rule.onNodeWithTag(LoginTestTags.Error)
            .assertIsDisplayed()
            .assertTextEquals(string(R.string.login_error_password_empty))
    }

    @Test
    fun submittingShowsLoadingAndDisablesButton() {
        show(LoginUiState(username = "alice", password = "password1", isSubmitting = true))

        rule.onNodeWithTag(LoginTestTags.Loading).assertIsDisplayed()
        rule.onNodeWithTag(LoginTestTags.Submit).assertIsNotEnabled()
    }

    @Test
    fun apiErrorIsShownAndInputIsKept() {
        show(LoginUiState(username = "alice", password = "password1", submitError = AppError.InvalidCredentials))

        rule.onNodeWithTag(LoginTestTags.Error)
            .assertIsDisplayed()
            .assertTextEquals(string(R.string.login_error_invalid_credentials))
        rule.onNodeWithTag(LoginTestTags.Submit).assertIsEnabled()
    }

    @Test
    fun noErrorShownInitially() {
        show(LoginUiState())

        rule.onNodeWithTag(LoginTestTags.Error).assertDoesNotExist()
    }
}
