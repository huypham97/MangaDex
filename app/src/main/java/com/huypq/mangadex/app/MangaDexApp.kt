package com.huypq.mangadex.app

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.huypq.mangadex.R
import com.huypq.mangadex.app.navigation.Login
import com.huypq.mangadex.app.navigation.Main
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.domain.model.AuthEvent
import com.huypq.mangadex.domain.repository.AuthRepository
import com.huypq.mangadex.feature.auth.LoginRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Duration of the slide animation played when the login screen opens or closes. */
private const val LOGIN_ANIM_MS = 300

/**
 * Root composable of the app. It owns the top-level navigation graph (the tabbed [Main] screen and
 * the full-screen [Login] flow) and shows a snackbar when the session expires.
 *
 * @param viewModel supplies the stream of auth events emitted by the repository.
 */
@Composable
fun MangaDexApp(viewModel: MangaDexViewModel = hiltViewModel()) {
    val snackbarHostState = remember { SnackbarHostState() }
    val sessionExpiredMessage = stringResource(R.string.error_session_expired)

    LaunchedEffect(viewModel) {
        viewModel.authEvent.collect { event ->
            when (event) {
                AuthEvent.SessionExpired -> snackbarHostState.showSnackbar(sessionExpiredMessage)
            }
        }
    }

    val rootNavController = rememberNavController()
    val openLogin: () -> Unit = remember(rootNavController) {
        { rootNavController.navigate(Login) { launchSingleTop = true } }
    }
    val closeLogin: () -> Unit = remember(rootNavController) {
        { rootNavController.popBackStack() }
    }

    NavHost(
        navController = rootNavController,
        startDestination = Main,
        modifier = Modifier
            .fillMaxSize()
            .background(MangaDexColors.Background),
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                tween(LOGIN_ANIM_MS),
            )
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                tween(LOGIN_ANIM_MS),
                targetOffset = { it / 4 },
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                tween(LOGIN_ANIM_MS),
                initialOffset = { it / 4 },
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                tween(LOGIN_ANIM_MS),
            )
        },
    ) {
        composable<Main> {
            MainScaffold(snackbarHostState = snackbarHostState, onLoginRequested = openLogin)
        }

        composable<Login> {
            LoginRoute(
                onLoggedIn = closeLogin,
                onNavigateBack = closeLogin,
            )
        }
    }
}

/**
 * Exposes authentication events to [MangaDexApp] so the UI can react to a session that expired
 * while the user was still using the app.
 *
 * @param authRepository source of [AuthEvent]s.
 */
@HiltViewModel
class MangaDexViewModel @Inject constructor(
    authRepository: AuthRepository,
) : ViewModel() {

    val authEvent: Flow<AuthEvent> = authRepository.authEvents
}