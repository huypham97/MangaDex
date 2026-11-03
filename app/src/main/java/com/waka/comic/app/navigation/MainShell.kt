package com.waka.comic.app.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.waka.comic.R
import com.waka.comic.core.session.AuthState
import com.waka.comic.feature.auth.presentation.gate.AuthGate
import com.waka.comic.feature.auth.presentation.profile.ProfileRoute
import com.waka.comic.feature.home.presentation.HomeRoute
import com.waka.comic.feature.home.presentation.model.HomeCategory
import com.waka.comic.feature.library.presentation.LibraryRouteScreen

/** Test tag của từng tab và nội dung placeholder (UI test). */
object MainShellTestTags {
    const val TabHome = "tab_home"
    const val TabLibrary = "tab_library"
    const val TabProfile = "tab_profile"
    const val HomeContent = "content_home"
    const val LibraryContent = "content_library"
}

private enum class TopLevelTab(
    val graph: Any,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val tag: String,
) {
    Home(HomeGraph, R.string.tab_home, Icons.Filled.Home, MainShellTestTags.TabHome),
    Library(
        LibraryGraph,
        R.string.tab_library,
        Icons.AutoMirrored.Filled.LibraryBooks,
        MainShellTestTags.TabLibrary
    ),
    Profile(ProfileGraph, R.string.tab_profile, Icons.Filled.Person, MainShellTestTags.TabProfile),
}

/**
 * Shell có Bottom Tab cố định `Trang chủ · Tủ truyện · Cá nhân` (PBI-05, thứ tự không đổi theo auth).
 * Tủ truyện và Cá nhân được bọc [AuthGate]; nội dung cập nhật ngay khi [authState] đổi, không cần restart.
 * [profileContent]/[homeContent] mặc định là màn thật; tách thành tham số để UI test không cần Hilt.
 * Home không tự điều hướng: nhận [onMangaClick]/[onShowAll]/[onSearch] từ `AppNavHost` (NavHost gốc).
 */
@Composable
fun MainShell(
    authState: AuthState,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    profileContent: @Composable () -> Unit = { ProfileRoute() },
    onMangaClick: (String) -> Unit = {},
    onShowAll: (HomeCategory) -> Unit = {},
    onSearch: () -> Unit = {},
    homeContent: @Composable () -> Unit = { HomeRoute(onMangaClick, onShowAll, onSearch) },
    libraryContent: @Composable () -> Unit = { LibraryRouteScreen(onMangaClick) }
) {
    val tabNavController = rememberNavController()
    val backStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        modifier = modifier,
        // Không chừa status bar ở đây: nền của từng tab phải vẽ xuyên qua (giống DetailScreen).
        // Mỗi màn con tự chừa status bar cho nội dung; NavigationBar tự lo inset phía dưới.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                TopLevelTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.hasRoute(tab.graph::class) } == true,
                        onClick = {
                            tabNavController.navigate(tab.graph) {
                                popUpTo(tabNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.labelRes)) },
                        modifier = Modifier.testTag(tab.tag),
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = tabNavController,
            startDestination = HomeGraph,
            enterTransition = NavTransitions.tabEnter,
            exitTransition = NavTransitions.tabExit,
            popEnterTransition = NavTransitions.tabEnter,
            popExitTransition = NavTransitions.tabExit,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            navigation<HomeGraph>(startDestination = HomeTab) {
                composable<HomeTab> {
                    // Home là public, không bọc AuthGate.
                    homeContent()
                }
            }
            navigation<LibraryGraph>(startDestination = LibraryTab) {
                composable<LibraryTab> {
                    AuthGate(authState = authState, onNavigateToLogin = onNavigateToLogin) {
                        libraryContent()
                    }
                }
            }
            navigation<ProfileGraph>(startDestination = ProfileTab) {
                composable<ProfileTab> {
                    AuthGate(authState = authState, onNavigateToLogin = onNavigateToLogin) {
                        profileContent()
                    }
                }
            }
        }
    }
}
