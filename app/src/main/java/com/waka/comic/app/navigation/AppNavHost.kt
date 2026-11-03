package com.waka.comic.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.waka.comic.core.session.AuthState
import com.waka.comic.feature.auth.presentation.login.LoginRoute
import com.waka.comic.feature.author.presentation.AuthorRouteScreen
import com.waka.comic.feature.browse.presentation.BrowseRouteScreen
import com.waka.comic.feature.detail.presentation.DetailRouteScreen
import com.waka.comic.feature.reader.presentation.ReaderRouteScreen
import com.waka.comic.feature.search.presentation.SearchRouteScreen

/**
 * NavHost gốc: `Main` (Bottom Tab), `Login` và các route full-screen (Detail/Browse/Search, hiện là placeholder).
 *
 * - R6: Login được đẩy lên trên tab đang mở; đăng nhập thành công hoặc đóng → `popBackStack()` về đúng tab đó
 *   (AuthGate của tab tự hiển thị nội dung mở khoá vì `authState` đã đổi).
 * - R7: logout xảy ra ngay trong tab Cá nhân; `authState` → LoggedOut nên AuthGate hiện màn Yêu cầu đăng nhập,
 *   không cần điều hướng.
 * [CẦN CHỐT: R6 và R7 là đề xuất, chưa được PO xác nhận.]
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    authState: AuthState,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Main,
        modifier = modifier,
        enterTransition = NavTransitions.enter,
        exitTransition = NavTransitions.exit,
        popEnterTransition = NavTransitions.popEnter,
        popExitTransition = NavTransitions.popExit,
    ) {
        composable<Main> {
            MainShell(
                authState = authState,
                onNavigateToLogin = {
                    // launchSingleTop: bấm nhiều lần chỉ mở một Login Screen (PBI-20).
                    navController.navigate(Login) { launchSingleTop = true }
                },
                // Home không tự navigate: các màn full-screen mở trên NavHost gốc nên không có BottomBar.
                onMangaClick = { id -> navController.navigate(DetailRoute(id)) },
                onShowAll = { category -> navController.navigate(BrowseRoute(category.name)) },
                onSearch = { navController.navigate(SearchRoute) { launchSingleTop = true } },
            )
        }
        composable<DetailRoute> { entry ->
            val mangaId = entry.toRoute<DetailRoute>().mangaId
            DetailRouteScreen(
                onBack = { navController.popBackStack() },
                onChapterClick = { chapterId ->
                    navController.navigate(
                        ReaderRoute(
                            chapterId = chapterId,
                            mangaId = mangaId,
                        )
                    )
                },
                // Login đẩy lên trên Detail; đóng/thành công = popBackStack về đúng Detail (X-4).
                onLoginRequired = { navController.navigate(Login) { launchSingleTop = true } },
                onAuthorClick = { id -> navController.navigateIfResumed { navigate(AuthorRoute(id)) } }
            )
        }
        composable<ReaderRoute> { entry ->
            val mangaId = entry.toRoute<ReaderRoute>().mangaId
            ReaderRouteScreen(
                onBack = { navController.popBackStack() },
                onNavigateToChapter = { chapterId ->
                    navController.navigate(ReaderRoute(chapterId, mangaId)) {
                        popUpTo<ReaderRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<BrowseRoute> {
            BrowseRouteScreen(
                onBack = { navController.popBackStack() },
                onMangaClick = { id -> navController.navigateIfResumed { navigate(DetailRoute(id)) } },
                onSearch = {
                    navController.navigateIfResumed {
                        navigate(SearchRoute) {
                            launchSingleTop = true
                        }
                    }
                },
            )
        }
        composable<SearchRoute> {
            SearchRouteScreen(
                onClose = { navController.popBackStack() },
                onMangaClick = { id -> navController.navigateIfResumed { navigate(DetailRoute(id)) } },
                onAuthorClick = { id -> navController.navigateIfResumed { navigate(AuthorRoute(id)) } },
            )
        }
        composable<AuthorRoute> {
            AuthorRouteScreen(
                onClose = { navController.popBackStack() },
                onMangaClick = { id -> navController.navigateIfResumed { navigate(DetailRoute(id)) } },
            )
        }
        composable<Login> {
            LoginRoute(
                onClose = { navController.popBackStack() },
                onLoginSuccess = { navController.popBackStack() },
            )
        }
    }
}
