package com.huypq.mangadex.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.core.designsystem.MangaDexTheme

/**
 * Themed top app bar with an optional title, back arrow, and trailing actions.
 *
 * @param modifier optional layout modifier.
 * @param title text shown in the bar; hidden when `null`.
 * @param onNavigateBack invoked by the back arrow; the arrow is hidden when `null`.
 * @param backContentDescription accessibility label for the back arrow.
 * @param actions trailing content shown at the end of the bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MangaDexTopBar(
    modifier: Modifier = Modifier,
    title: String? = null,
    onNavigateBack: (() -> Unit)? = null,
    backContentDescription: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        modifier = modifier,
        title = {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MangaDexColors.OnBackground,
                    maxLines = 1,
                )
            }
        },
        navigationIcon = {
            if (onNavigateBack != null) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = backContentDescription,
                        tint = MangaDexColors.OnBackground,
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MangaDexColors.Background,
            scrolledContainerColor = MangaDexColors.Background,
            navigationIconContentColor = MangaDexColors.OnBackground,
            titleContentColor = MangaDexColors.OnBackground,
            actionIconContentColor = MangaDexColors.OnBackground,
        ),
    )
}

@Preview
@Composable
private fun MangaDexTopBarPreview() {
    MangaDexTheme {
        Column {
            MangaDexTopBar(
                title = "Manga Details",
                onNavigateBack = {},
                backContentDescription = "Back",
                actions = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = MangaDexColors.OnBackground,
                        )
                    }
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MangaDexColors.OnBackground,
                        )
                    }
                },
            )
        }
    }
}
