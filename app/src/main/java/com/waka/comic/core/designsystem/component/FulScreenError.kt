package com.waka.comic.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import com.waka.comic.core.designsystem.theme.WakaTheme

const val FullScreenErrorTag = "full_screen_error"

/** Lỗi chiếm cả vùng nội dung (lần tải đầu thất bại): [message] + nút Thử lại ([ErrorBlock]) ở giữa. */
@Composable
fun FullScreenError(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .testTag(FullScreenErrorTag)
            .fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        ErrorBlock(message = message, onRetry = onRetry)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun FullScreenErrorPreview() {
    WakaTheme {
        FullScreenError(
            message = "Không có kết nối mạng. Vui lòng thử lại.",
            onRetry = {})
    }
}
