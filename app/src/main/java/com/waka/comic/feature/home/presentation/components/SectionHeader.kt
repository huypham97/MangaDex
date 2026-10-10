package com.waka.comic.feature.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaTheme

/** Tiêu đề khối (trái, trắng đậm) và nút "Tất cả" (phải, cam). */
@Composable
fun SectionHeader(
    title: String,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        TextButton(onClick = onShowAll) {
            Text(
                text = stringResource(R.string.home_show_all),
                style = MaterialTheme.typography.bodyMedium,
                color = WakaHomeAccent,
            )
        }
    }
}

@Preview
@Composable
private fun SectionHeaderPreview() {
    WakaTheme {
        SectionHeader(
            title = "Truyện Mới Cập Nhật",
            onShowAll = {},
        )
    }
}
