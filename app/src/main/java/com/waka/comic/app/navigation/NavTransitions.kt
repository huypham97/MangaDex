package com.waka.comic.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute

private typealias Scope = AnimatedContentTransitionScope<NavBackStackEntry>

internal object NavTransitions {
    private const val DURATION = 260
    private const val FADE = 180
    private const val SHIFT = 4
    private val easing = FastOutSlowInEasing

    private fun NavDestination.isReader() = hasRoute<ReaderRoute>()
    private fun NavDestination.isLogin() = hasRoute<Login>()

    private val Scope.from get() = initialState.destination
    private val Scope.to get() = targetState.destination

    val enter: Scope.() -> EnterTransition = {
        when {
            to.isReader() || from.isReader() -> EnterTransition.None
            to.isLogin() -> slideInVertically(tween(DURATION, easing = easing)) { it }
            else -> slideInHorizontally(tween(DURATION, easing = easing)) { it / SHIFT } +
                    fadeIn(tween(FADE))
        }
    }

    val exit: Scope.() -> ExitTransition = {
        when {
            to.isReader() || from.isReader() -> ExitTransition.None
            to.isLogin() -> fadeOut(tween(DURATION), targetAlpha = 0.98f)
            else -> slideOutHorizontally(tween(DURATION, easing = easing)) { -it / SHIFT } +
                    fadeOut(tween(FADE))
        }
    }

    val popEnter: Scope.() -> EnterTransition = {
        when {
            to.isReader() || from.isReader() -> EnterTransition.None
            from.isLogin() -> EnterTransition.None
            else -> slideInHorizontally(tween(DURATION, easing = easing)) { -it / SHIFT } +
                    fadeIn(tween(FADE))
        }
    }

    val popExit: Scope.() -> ExitTransition = {
        when {
            to.isReader() || from.isReader() -> ExitTransition.None
            from.isLogin() -> slideOutVertically(tween(DURATION, easing = easing)) { it } +
                    fadeOut(tween(FADE))

            else -> slideOutHorizontally(tween(DURATION, easing = easing)) { it / SHIFT } +
                    fadeOut(tween(FADE))
        }
    }

    val tabEnter: Scope.() -> EnterTransition = { fadeIn(tween(FADE, easing = easing)) }
    val tabExit: Scope.() -> ExitTransition = { fadeOut(tween(FADE, easing = easing)) }
}