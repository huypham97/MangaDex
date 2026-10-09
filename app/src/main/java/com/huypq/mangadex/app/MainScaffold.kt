package com.huypq.mangadex.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.huypq.mangadex.app.navigation.MangaDexTab
import com.huypq.mangadex.app.navigation.TabNavHost
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.core.designsystem.components.MangaDexBottomBar
import com.huypq.mangadex.core.designsystem.components.MangaDexTabItem
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/**
 * The signed-in shell of the app: a bottom bar with the three top-level tabs, a shared snackbar
 * host, and the tab navigation graph.
 *
 * @param snackbarHostState shared host so child screens and the app root can show messages.
 * @param onLoginRequested called when a protected tab needs the user to sign in first.
 * @param modifier optional layout modifier applied to the scaffold.
 */
@Composable
fun MainScaffold(
    snackbarHostState: SnackbarHostState,
    onLoginRequested: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabNavController = rememberNavController()
    val backStackEntry by tabNavController.currentBackStackEntryAsState()
    val selectedIndex = MangaDexTab.indexOf(backStackEntry?.destination)

    val items: ImmutableList<MangaDexTabItem> = MangaDexTab.entries
        .map { tab -> MangaDexTabItem(stringResource(tab.labelRes), tab.icon) }
        .toImmutableList()

    val onTabSelected = remember(tabNavController, selectedIndex) {
        { index: Int ->
            // Standard bottom-nav pattern: one saved back-stack entry per tab, no duplicates.
            if (index != selectedIndex) {
                tabNavController.navigate(MangaDexTab.entries[index].destination) {
                    popUpTo(tabNavController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MangaDexColors.Background,
        contentColor = MangaDexColors.OnBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            MangaDexBottomBar(
                items = items,
                selectedIndex = selectedIndex,
                onSelect = onTabSelected,
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        TabNavHost(
            navController = tabNavController,
            onLoginRequested = onLoginRequested,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }
}