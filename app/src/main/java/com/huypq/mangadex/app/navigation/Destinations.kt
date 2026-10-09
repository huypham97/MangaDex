package com.huypq.mangadex.app.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.huypq.mangadex.R
import kotlinx.serialization.Serializable

/** Root route that hosts the tabbed main shell ([com.huypq.mangadex.app.MainScaffold]). */
@Serializable
data object Main

/** Home tab route. */
@Serializable
data object Home

/** Library tab route (requires authentication). */
@Serializable
data object Library

/** Profile tab route (requires authentication). */
@Serializable
data object Profile

/** Full-screen login route shown on top of the main shell. */
@Serializable
data object Login

/**
 * The tabs shown in the bottom bar, in display order.
 *
 * @property destination the navigation route this tab opens.
 * @property labelRes string resource for the tab label.
 * @property icon icon shown in the bottom bar.
 */
enum class MangaDexTab(
    val destination: Any,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    HOME(destination = Home, labelRes = R.string.tab_home, Icons.Filled.Home),
    LIBRARY(destination = Library, labelRes = R.string.tab_library, Icons.Filled.BookmarkBorder),
    PROFILE(destination = Profile, labelRes = R.string.tab_profile, Icons.Filled.Person),
    ;

    companion object {
        /** Returns the tab index matching [destination], defaulting to the Home tab. */
        fun indexOf(destination: NavDestination?): Int = when {
            destination?.hasRoute<Library>() == true -> LIBRARY.ordinal
            destination?.hasRoute<Profile>() == true -> PROFILE.ordinal
            else -> HOME.ordinal
        }
    }
}
