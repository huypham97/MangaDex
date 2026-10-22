package com.waka.comic.feature.library.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaTheme

object LibraryTestTags {
    const val Edit = "library_edit"
    const val SelectAll = "library_select_all"
    const val Delete = "library_delete"
    const val CloseSelection = "library_close_selection"
    const val Row = "library_row"
}

/** Header thường: tiêu đề + bút */
@Composable
fun LibraryHeader(
    showEdit: Boolean,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.library_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (showEdit) {
            IconButton(onClick = onEdit, modifier = Modifier.testTag(LibraryTestTags.Edit)) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.library_edit_cd),
                )
            }
        }
    }
}

/** Header chế độ chọn: checkbox "Chọn tất cả" + số đã chọn, thùng rác (khoá khi chưa chọn), X (B15-29, B15-35). */
@Composable
fun LibrarySelectionHeader(
    allSelected: Boolean,
    selectedCount: Int,
    deleteEnabled: Boolean,
    enabled: Boolean,
    onToggleAll: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = allSelected,
            onCheckedChange = { onToggleAll() },
            enabled = enabled,
            colors = CheckboxDefaults.colors(checkedColor = WakaHomeAccent),
            modifier = Modifier.testTag(LibraryTestTags.SelectAll),
        )
        Text(
            text = if (selectedCount > 0) {
                stringResource(R.string.library_selected_count, selectedCount)
            } else {
                stringResource(R.string.library_select_all)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = onDelete,
            enabled = deleteEnabled && enabled,
            modifier = Modifier.testTag(LibraryTestTags.Delete)
        ) {
            Icon(
                Icons.Filled.Delete,
                contentDescription = stringResource(R.string.library_delete_cd),
            )
        }
        IconButton(
            onClick = onClose,
            enabled = enabled,
            modifier = Modifier.testTag(LibraryTestTags.CloseSelection),
        ) {
            Icon(
                Icons.Filled.Close,
                contentDescription = stringResource(R.string.library_close_selection_cd),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 160)
@Composable
private fun LibraryHeaderWithEditPreview() {
    WakaTheme { LibraryHeader(showEdit = true, onEdit = {}) }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 160)
@Composable
private fun LibrarySelectionHeaderAllSelectedPreview() {
    WakaTheme {
        LibrarySelectionHeader(
            allSelected = true,
            selectedCount = 6,
            deleteEnabled = true,
            enabled = true,
            onToggleAll = {},
            onDelete = {},
            onClose = {},
        )
    }
}
