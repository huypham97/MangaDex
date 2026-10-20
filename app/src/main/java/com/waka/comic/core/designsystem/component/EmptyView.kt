package com.waka.comic.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaTheme

const val EmptyViewTag = "empty_view"

/** Trạng thái rỗng: [icon] tuỳ chọn, [message], và một nút hành động tuỳ chọn (vd. "Xóa bộ lọc"). */
@Composable
fun EmptyView(
    message: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .testTag(EmptyViewTag)
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        icon?.invoke()
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionLabel, color = WakaHomeAccent) }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun EmptyViewPreview() {
    WakaTheme {
        EmptyView(
            message = "Không có kết quả tìm kiếm",
            actionLabel = "Xóa bộ lọc",
            onAction = {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun EmptyViewMessageOnlyPreview() {
    WakaTheme { EmptyView(message = "Danh sách trống") }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun EmptyViewWithIconPreview() {
    WakaTheme {
        EmptyView(
            message = "Chưa có truyện nào",
            icon = { Text("📚") },
        )
    }
}
