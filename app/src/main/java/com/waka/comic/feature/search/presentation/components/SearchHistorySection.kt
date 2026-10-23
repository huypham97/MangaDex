package com.waka.comic.feature.search.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaFieldContainer
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.feature.search.domain.model.SearchHistoryItem

/**
 * Khối "Lịch sử tìm kiếm" ở trạng thái Idle: tiêu đề + thùng rác (xoá tất cả) và các chip (D4, D6).
 * Rỗng thì không vẽ. Màu lấy từ theme (chip nền [WakaFieldContainer], không viền).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchHistorySection(
    history: List<SearchHistoryItem>,
    onChipClick: (String) -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (history.isEmpty()) return
    Column(
        modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.search_history_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            IconButton(onClick = onClearClick) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.search_history_clear_cd),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            history.forEach { item ->
                AssistChip(
                    onClick = { onChipClick(item.keyword) },
                    label = {
                        Text(
                            item.keyword,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Color(0xFF333333),
                        labelColor = Color(0xFF999999),
                    ),
                    shape = RoundedCornerShape(18.dp),
                    border = null,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchHistorySectionPreview() {
    WakaTheme {
        SearchHistorySection(
            history = listOf(
                SearchHistoryItem(keyword = "One Piece", createdAt = 1L),
                SearchHistoryItem(keyword = "Naruto", createdAt = 2L),
                SearchHistoryItem(keyword = "Solo Leveling", createdAt = 3L),
            ),
            onChipClick = {},
            onClearClick = {},
        )
    }
}

