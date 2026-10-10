package com.waka.comic.feature.auth

import androidx.compose.material3.Text
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.session.AuthState
import com.waka.comic.feature.auth.presentation.gate.AUTH_GATE_LOADING_TAG
import com.waka.comic.feature.auth.presentation.gate.AuthGate
import com.waka.comic.feature.auth.presentation.gate.LOGIN_REQUIRED_TAG
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import androidx.compose.ui.Modifier

class AuthGateTest {

    @get:Rule
    val rule = createComposeRule()

    private var loginClicks = 0

    private fun show(state: AuthState) {
        rule.setContent {
            WakaTheme {
                AuthGate(authState = state, onNavigateToLogin = { loginClicks++ }, loggedInContent = {
                    Text("secret", Modifier.testTag(CONTENT_TAG))
                })
            }
        }
    }

    @Test
    fun unknownShowsLoadingOnly() {
        show(AuthState.Unknown)

        rule.onNodeWithTag(AUTH_GATE_LOADING_TAG).assertIsDisplayed()
        rule.onNodeWithTag(CONTENT_TAG).assertDoesNotExist()
        rule.onNodeWithTag(LOGIN_REQUIRED_TAG).assertDoesNotExist()
    }

    @Test
    fun loggedOutShowsLoginRequiredAndHidesContent() {
        show(AuthState.LoggedOut)

        rule.onNodeWithTag(LOGIN_REQUIRED_TAG).assertIsDisplayed()
        rule.onNodeWithTag(CONTENT_TAG).assertDoesNotExist()
    }

    @Test
    fun tappingLoginRequiredNavigatesToLogin() {
        show(AuthState.LoggedOut)

        rule.onNodeWithTag(LOGIN_REQUIRED_TAG).performClick()

        assertEquals(1, loginClicks)
    }

    @Test
    fun loggedInShowsContent() {
        show(AuthState.LoggedIn("u1"))

        rule.onNodeWithTag(CONTENT_TAG).assertIsDisplayed()
        rule.onNodeWithTag(LOGIN_REQUIRED_TAG).assertDoesNotExist()
    }

    private companion object {
        const val CONTENT_TAG = "gate_content"
    }
}
