package com.waka.comic.feature.reader.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.core.datastore.ReaderPreferences
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaTheme

/** Hàng chỉnh độ sáng: mặt trời nhỏ, slider cam, mặt trời lớn (Reader 6). */
@Composable
fun BrightnessSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.LightMode,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = WakaHomeAccent,
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = ReaderPreferences.MIN_BRIGHTNESS..1f,
            colors = SliderDefaults.colors(
                thumbColor = WakaHomeAccent,
                activeTrackColor = WakaHomeAccent,
                inactiveTickColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
            ),
            modifier = Modifier.weight(1f),
        )
        Icon(
            Icons.Outlined.LightMode,
            contentDescription = null,
            modifier = Modifier.size(26.dp),
            tint = WakaHomeAccent,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1C1C1E)
@Composable
private fun BrightnessSliderPreview() {
    WakaTheme {
        BrightnessSlider(
            value = 0.7f,
            onValueChange = {},
            onValueChangeFinished = {},
        )
    }
}
