package com.waka.comic.app.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.waka.comic.R

/** Màn tạm cho route full-screen chưa triển khai (Chi tiết, Duyệt, Tìm kiếm); có nút quay lại. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceholderRouteScreen(
    @StringRes textRes: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back_cd))
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Text(
                text = listOfNotNull(stringResource(textRes), detail).joinToString("\n"),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}
