package com.waka.comic.feature.reader.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaDetailButtonText
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaHomePanel
import com.waka.comic.feature.reader.presentation.ReaderBackground
import com.waka.comic.feature.reader.presentation.ReaderMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsSheet(
    mode: ReaderMode,
    background: ReaderBackground,
    lockRotation: Boolean,
    keepScreenOn: Boolean,
    volumeKeys: Boolean,
    onModeChange: (ReaderMode) -> Unit,
    onBackgroundChange: (ReaderBackground) -> Unit,
    onLockRotationChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onVolumeKeysChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = WakaHomePanel) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(R.string.reader_settings_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Section(R.string.reader_mode_title) {
                Chip(R.string.reader_mode_vertical, mode == ReaderMode.VERTICAL) {
                    onModeChange(ReaderMode.VERTICAL)
                }
                Chip(R.string.reader_mode_ltr, mode == ReaderMode.HORIZONTAL_LTR) {
                    onModeChange(ReaderMode.HORIZONTAL_LTR)
                }
                Chip(R.string.reader_mode_rtl, mode == ReaderMode.HORIZONTAL_RTL) {
                    onModeChange(ReaderMode.HORIZONTAL_RTL)
                }
            }
            Section(R.string.reader_bg_title) {
                Chip(R.string.reader_bg_black, background == ReaderBackground.BLACK) {
                    onBackgroundChange(ReaderBackground.BLACK)
                }
                Chip(R.string.reader_bg_gray, background == ReaderBackground.GRAY) {
                    onBackgroundChange(ReaderBackground.GRAY)
                }
                Chip(R.string.reader_bg_white, background == ReaderBackground.WHITE) {
                    onBackgroundChange(ReaderBackground.WHITE)
                }
            }
            ToggleRow(R.string.reader_lock_rotation, lockRotation, onLockRotationChange)
            ToggleRow(R.string.reader_keep_screen_on, keepScreenOn, onKeepScreenOnChange)
            ToggleRow(R.string.reader_volume_keys, volumeKeys, onVolumeKeysChange)
        }
    }
}

@Composable
private fun Section(titlesRes: Int, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(titlesRes),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}

@Composable
private fun Chip(labelRes: Int, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(stringResource(labelRes)) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = WakaHomeAccent,
            selectedLabelColor = WakaDetailButtonText,
        )
    )
}

@Composable
private fun ToggleRow(labelRes: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(labelRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = WakaHomeAccent,
                checkedThumbColor = WakaDetailButtonText,
            )
        )
    }
}
