package com.waka.comic.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaTextHint
import com.waka.comic.core.designsystem.theme.WakaTheme

const val ScrollableTabsTag = "scrollable_tabs"

/** Tab cuộn ngang, tab được chọn có chữ trắng đậm và gạch chân cam ngắn (theo ảnh UI). Dùng lại [ChipOption] làm mô tả tab. */
@Composable
fun ScrollableTabs(
    tabs: List<ChipOption>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    equalWidth: Boolean = false,
) {
    Row(
        modifier = modifier
            .testTag(ScrollableTabsTag)
            .fillMaxWidth()
            .then(if (equalWidth) Modifier else Modifier.horizontalScroll(rememberScrollState())),
    ) {
        tabs.forEach { tab ->
            val isSelected = tab.id == selectedId
            Box(
                modifier = (if (equalWidth) Modifier.weight(1f) else Modifier)
                    .height(44.dp)
                    .clickable { onSelect(tab.id) }
                    .semantics { selected = isSelected; role = Role.Tab }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else WakaTextHint,
                    maxLines = 1,
                )
                if (isSelected) {
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .width(20.dp)
                            .height(2.dp)
                            .background(WakaHomeAccent),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun ScrollableTabsPreview() {
    WakaTheme {
        ScrollableTabs(
            tabs = listOf(
                "Tất cả",
                "Action",
                "Adventure",
                "Comedy",
                "Drama",
                "Fantasy"
            ).map { ChipOption(it, it) },
            selectedId = "Action",
            onSelect = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun ScrollableTabsNoneSelectedPreview() {
    WakaTheme {
        ScrollableTabs(
            tabs = listOf("Tất cả", "Action", "Adventure").map { ChipOption(it, it) },
            selectedId = null,
            onSelect = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun ScrollableTabsEmptyPreview() {
    WakaTheme { ScrollableTabs(tabs = emptyList(), selectedId = null, onSelect = {}) }
}
