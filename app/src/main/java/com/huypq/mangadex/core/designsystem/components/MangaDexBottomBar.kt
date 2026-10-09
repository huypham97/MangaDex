package com.huypq.mangadex.core.designsystem.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.core.designsystem.MangaDexTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * One entry in the bottom navigation bar.
 *
 * @property label text shown under the icon.
 * @property icon glyph shown for the tab.
 */
@Immutable
data class MangaDexTabItem(
    val label: String,
    val icon: ImageVector,
)

/**
 * Themed bottom navigation bar.
 *
 * @param items tabs to show, in display order.
 * @param selectedIndex index of the currently selected tab.
 * @param onSelect invoked with the index of the tab the user tapped.
 * @param modifier optional layout modifier.
 */
@Composable
fun MangaDexBottomBar(
    items: ImmutableList<MangaDexTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MangaDexColors.Accent,
        selectedTextColor = MangaDexColors.Accent,
        unselectedIconColor = MangaDexColors.Placeholder,
        unselectedTextColor = MangaDexColors.Placeholder,
        indicatorColor = Color.Transparent,
    )

    NavigationBar(
        modifier = modifier,
        containerColor = MangaDexColors.Background,
        tonalElevation = 0.dp,
    ) {
        items.forEachIndexed { index, item ->
            key(item.label) {
                NavigationBarItem(
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(text = item.label, style = MaterialTheme.typography.labelMedium)
                    },
                    alwaysShowLabel = true,
                    colors = itemColors,
                )
            }
        }
    }
}

@Preview
@Composable
private fun MangaDexBottomBarPreview() {
    val items = persistentListOf(
        MangaDexTabItem(label = "Home", icon = Icons.Default.Home),
        MangaDexTabItem(label = "Search", icon = Icons.Default.Search),
        MangaDexTabItem(label = "Library", icon = Icons.Default.Bookmark),
        MangaDexTabItem(label = "Settings", icon = Icons.Default.Settings),
    )
    MangaDexTheme {
        MangaDexBottomBar(
            items = items,
            selectedIndex = 0,
            onSelect = {},
        )
    }
}
