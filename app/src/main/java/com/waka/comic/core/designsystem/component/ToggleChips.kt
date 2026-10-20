package com.waka.comic.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.core.designsystem.theme.WakaFieldContainer
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaTextHint
import com.waka.comic.core.designsystem.theme.WakaTheme

const val ToggleChipsTag = "toggle_chips"

data class ChipOption(val id: String, val label: String)

private val ChipShape = RoundedCornerShape(50)

@Composable
fun ToggleChips(
    options: List<ChipOption>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .testTag(ToggleChipsTag)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        options.forEach { option ->
            val isSelected = option.id == selectedId
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .clip(ChipShape)
                    .background(if (isSelected) WakaHomeAccent.copy(alpha = 0.10f) else WakaFieldContainer)
                    .then(
                        if (isSelected) Modifier.border(
                            1.dp,
                            WakaHomeAccent,
                            ChipShape,
                        ) else Modifier
                    )
                    .clickable { onSelect(option.id) }
                    .semantics { selected = isSelected; role = Role.RadioButton },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                    color = if (isSelected) WakaHomeAccent else WakaTextHint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(widthDp = 360, showBackground = true, backgroundColor = 0xFF1C1C1E)
@Composable
private fun ToggleChipsPreview() {
    WakaTheme {
        ToggleChips(
            options = listOf(
                ChipOption("ongoing", "ĐANG RA"),
                ChipOption("completed", "ĐÃ HOÀN THÀNH"),
            ),
            selectedId = "ongoing",
            onSelect = {},
        )
    }
}

@Preview(widthDp = 360, showBackground = true, backgroundColor = 0xFF1C1C1E)
@Composable
private fun ToggleChipsNoneSelectedPreview() {
    WakaTheme {
        ToggleChips(
            options = listOf(
                ChipOption("ongoing", "ĐANG RA"),
                ChipOption("completed", "ĐÃ HOÀN THÀNH"),
            ),
            selectedId = null,
            onSelect = {},
        )
    }
}

@Preview(widthDp = 360, showBackground = true, backgroundColor = 0xFF1C1C1E)
@Composable
private fun ToggleChipsEmptyPreview() {
    WakaTheme { ToggleChips(options = emptyList(), selectedId = null, onSelect = {}) }
}
