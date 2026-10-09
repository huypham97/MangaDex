package com.huypq.mangadex.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.huypq.mangadex.R
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.core.designsystem.MangaDexTheme
import com.huypq.mangadex.core.designsystem.components.EmptyView
import com.huypq.mangadex.core.designsystem.components.MangaDexTopBar

/**
 * Home tab. Currently a placeholder that will host the discovery feed.
 *
 * @param modifier optional layout modifier.
 */
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MangaDexColors.Background),
    ) {
        MangaDexTopBar(title = stringResource(R.string.home_title))

        EmptyView(
            title = stringResource(R.string.home_placeholder_title),
            message = stringResource(R.string.home_placeholder_message),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Preview(name = "Home", showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun HomeScreenPreview() {
    MangaDexTheme {
        HomeScreen()
    }
}