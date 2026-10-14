package com.waka.comic.feature.detail.presentation.chapters.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.feature.detail.domain.model.SortOrder

@Composable
fun SortButton(
    sortOrder: SortOrder,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clickable(onClick = onToggle)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(
                if (sortOrder == SortOrder.LATEST) R.string.detail_sort_latest else R.string.detail_sort_oldest,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Icon(
            imageVector = Icons.Filled.SwapVert,
            contentDescription = stringResource(R.string.detail_sort_cd),
            modifier = Modifier.size(24.dp),
            tint = WakaHomeAccent,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun SortButtonPreviews() {
    Surface {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Trạng thái: LATEST (Mới nhất)
            SortButton(
                sortOrder = SortOrder.LATEST,
                onToggle = {},
            )

            // Trạng thái: OLDEST (Cũ nhất - hoặc giá trị ngược lại của SortOrder tùy cấu hình)
            SortButton(
                sortOrder = SortOrder.OLDEST,
                onToggle = {}
            )
        }
    }
}