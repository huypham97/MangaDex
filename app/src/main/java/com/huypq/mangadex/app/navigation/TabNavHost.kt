package com.huypq.mangadex.app.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.huypq.mangadex.feature.auth.AuthGate
import com.huypq.mangadex.feature.home.HomeScreen
import com.huypq.mangadex.feature.library.LibraryScreen
import com.huypq.mangadex.feature.profile.ProfileRoute

/**
 * Navigation graph for the three bottom-bar tabs. Protected tabs are wrapped in [AuthGate], which
 * shows a sign-in prompt until the user is authenticated.
 *
 * @param navController controller owned by the bottom bar.
 * @param onLoginRequested forwards the sign-in request to the app root.
 * @param modifier optional layout modifier.
 */
@Composable
fun TabNavHost(
    navController: NavHostController,
    onLoginRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Tab switches are instant; no enter/exit animation is desired here.
    NavHost(
        navController = navController,
        startDestination = Home,
        modifier = modifier,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
    ) {
        composable<Home> {
            HomeScreen()
        }

        composable<Library> {
            AuthGate(onLoginRequested = onLoginRequested) {
                LibraryScreen()
            }
        }

        composable<Profile> {
            AuthGate(onLoginRequested = onLoginRequested) {
                ProfileRoute()
            }
        }
    }
}