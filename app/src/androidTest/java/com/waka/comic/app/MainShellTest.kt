package com.waka.comic.app

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.waka.comic.app.navigation.MainShell
import com.waka.comic.app.navigation.MainShellTestTags
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.session.AuthState
import com.waka.comic.feature.auth.presentation.gate.LOGIN_REQUIRED_TAG
import org.junit.Rule
import org.junit.Test

/** `profileContent` và `homeContent` được thay bằng stub để không cần Hilt. */
class MainShellTest {

    @get:Rule
    val rule = createComposeRule()

    private var authState by mutableStateOf<AuthState>(AuthState.LoggedOut)

    private fun show() {
        rule.setContent {
            WakaTheme {
                MainShell(
                    authState = authState,
                    onNavigateToLogin = {},
                    profileContent = { Text("profile", Modifier.testTag(PROFILE_TAG)) },
                    homeContent = { Text("home", Modifier.testTag(MainShellTestTags.HomeContent)) },
                )
            }
        }
    }

    @Test
    fun tabsAreAlwaysThreeAndHomeIsPublic() {
        show()

        rule.onNodeWithTag(MainShellTestTags.TabHome).assertIsDisplayed()
        rule.onNodeWithTag(MainShellTestTags.TabLibrary).assertIsDisplayed()
        rule.onNodeWithTag(MainShellTestTags.TabProfile).assertIsDisplayed()
        rule.onNodeWithTag(MainShellTestTags.HomeContent).assertIsDisplayed()
    }

    @Test
    fun loggedOutLibraryAndProfileShowLoginRequired() {
        show()

        rule.onNodeWithTag(MainShellTestTags.TabLibrary).performClick()
        rule.onNodeWithTag(LOGIN_REQUIRED_TAG).assertIsDisplayed()
        rule.onNodeWithTag(MainShellTestTags.LibraryContent).assertDoesNotExist()

        rule.onNodeWithTag(MainShellTestTags.TabProfile).performClick()
        rule.onNodeWithTag(LOGIN_REQUIRED_TAG).assertIsDisplayed()
        rule.onNodeWithTag(PROFILE_TAG).assertDoesNotExist()
    }

    @Test
    fun contentUpdatesImmediatelyWhenAuthStateChanges() {
        show()
        rule.onNodeWithTag(MainShellTestTags.TabProfile).performClick()
        rule.onNodeWithTag(LOGIN_REQUIRED_TAG).assertIsDisplayed()

        authState = AuthState.LoggedIn("u1")
        rule.waitForIdle()
        rule.onNodeWithTag(PROFILE_TAG).assertIsDisplayed()

        authState = AuthState.LoggedOut
        rule.waitForIdle()
        rule.onNodeWithTag(LOGIN_REQUIRED_TAG).assertIsDisplayed()
        rule.onNodeWithTag(PROFILE_TAG).assertDoesNotExist()
    }

    @Test
    fun loggedInLibraryShowsContent() {
        authState = AuthState.LoggedIn("u1")
        show()

        rule.onNodeWithTag(MainShellTestTags.TabLibrary).performClick()

        rule.onNodeWithTag(MainShellTestTags.LibraryContent).assertIsDisplayed()
    }

    private companion object {
        const val PROFILE_TAG = "profile_stub"
    }
}
