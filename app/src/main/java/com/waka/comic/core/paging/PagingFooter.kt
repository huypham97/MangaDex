package com.waka.comic.core.paging

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import com.waka.comic.core.common.asMessage
import com.waka.comic.core.designsystem.component.ErrorBlock
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.network.ErrorMapper

@Composable
fun PagingFooter(loadState: LoadState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    when (loadState) {
        LoadState.Loading -> Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = WakaHomeAccent,
                strokeWidth = 2.dp,
            )
        }

        is LoadState.Error -> ErrorBlock(
            message = ErrorMapper.map(loadState.error).asMessage(),
            onRetry = onRetry,
            modifier = modifier,
        )

        is LoadState.NotLoading -> Unit
    }
}