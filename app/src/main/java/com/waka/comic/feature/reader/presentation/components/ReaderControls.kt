package com.waka.comic.feature.reader.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaHomePanel
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.model.Chapter
import com.waka.comic.feature.reader.presentation.ReaderPanel
import kotlin.math.roundToInt

private val ControlsBackground = WakaHomePanel.copy(alpha = 0.9f)
private const val DisabledAlpha = 0.3f

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReaderTopBar(
    mangaTitle: String,
    chapter: Chapter?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ControlsBackground)
            .windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.common_back_cd),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        val chapterTitle = readerChapterTitle(chapter)
        Column(
            Modifier
                .weight(1f)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = chapterTitle ?: mangaTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (chapterTitle != null && mangaTitle.isNotBlank()) {
                Text(
                    text = mangaTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Thanh dưới hai tầng: tầng trên là `‹ Chương N ›` hoặc slider độ sáng khi [panel] là Brightness (Reader 6);
 * tầng dưới có Mục lục và Độ sáng. "Đọc tự động" ẩn hẳn (D10).
 * [brightness] null → slider bắt đầu từ độ sáng hệ thống.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReaderBottomBar(
    chapter: Chapter?,
    currentPage: Int,
    totalPages: Int,
    onSeek: (Int) -> Unit,
    canGoPrev: Boolean,
    canGoNext: Boolean,
    panel: ReaderPanel,
    brightness: Float?,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onOpenDrawer: () -> Unit,
    onToggleBrightnessPanel: () -> Unit,
    onOpenSettings: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onBrightnessChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .background(ControlsBackground)
            .windowInsetsPadding(WindowInsets.navigationBarsIgnoringVisibility)
    ) {
        if (totalPages > 1) {
            ReaderScrubber(currentPage = currentPage, totalPages = totalPages, onSeek = onSeek)
        }
        if (panel == ReaderPanel.Brightness) {
            val context = LocalContext.current
            BrightnessSlider(
                value = brightness ?: context.systemBrightness(),
                onValueChange = onBrightnessChange,
                onValueChangeFinished = onBrightnessChangeFinished,
                modifier = Modifier.height(56.dp),
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ChapterStepButton(
                    Icons.Filled.ChevronLeft,
                    R.string.reader_prev_cd,
                    canGoPrev,
                    onPrev,
                )
                Text(
                    text = chapterLabel(chapter),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
                ChapterStepButton(
                    Icons.Filled.ChevronRight,
                    R.string.reader_next_cd,
                    canGoNext,
                    onNext,
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Absolute.SpaceEvenly) {
            BottomAction(
                icon = Icons.AutoMirrored.Outlined.FormatListBulleted,
                label = stringResource(R.string.reader_toc),
                selected = false,
                onClick = onOpenDrawer,
                modifier = Modifier.weight(1f),
            )
            BottomAction(
                icon = Icons.Outlined.LightMode,
                label = stringResource(R.string.reader_brightness),
                selected = panel == ReaderPanel.Brightness,
                onClick = onToggleBrightnessPanel,
                modifier = Modifier.weight(1f),
            )
            BottomAction(
                icon = Icons.Outlined.Settings,
                label = stringResource(R.string.reader_settings),
                selected = false,
                onClick = onOpenSettings,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ReaderScrubber(currentPage: Int, totalPages: Int, onSeek: (Int) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Text(
            text = stringResource(R.string.reader_page_progress, currentPage + 1, totalPages),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Slider(
            value = currentPage.toFloat(),
            onValueChange = { onSeek(it.roundToInt().coerceIn(0, totalPages - 1)) },
            valueRange = 0f..(totalPages - 1).toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = WakaHomeAccent,
                activeTrackColor = WakaHomeAccent,
                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
            )
        )
    }
}

@Composable
private fun ChapterStepButton(
    icon: ImageVector,
    descriptionRes: Int,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(56.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = stringResource(descriptionRes),
            modifier = Modifier.size(32.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else DisabledAlpha),
        )
    }
}

@Composable
private fun BottomAction(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (selected) WakaHomeAccent else MaterialTheme.colorScheme.onSurface
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

/** "Chương N" hoặc "Chương không xác định" (D13); chưa tải được chương thì để trống. */
@Composable
private fun chapterLabel(chapter: Chapter?): String = when {
    chapter == null -> ""
    chapter.number != null -> stringResource(R.string.detail_chapter_number, chapter.number)
    else -> stringResource(R.string.detail_chapter_unknown)
}

@Composable
private fun readerChapterTitle(chapter: Chapter?): String? {
    if (chapter == null) return null
    val title = chapter.title?.takeIf { it.isNotBlank() }
    return when {
        chapter.number != null && title != null -> stringResource(
            R.string.reader_chapter_title,
            chapter.number,
            title,
        )

        chapter.number != null -> stringResource(R.string.detail_chapter_number, chapter.number)
        else -> title
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun ReaderTopBarPreview() {
    val sampleChapter = Chapter("c12", "Vol. 1", "12", "Hành trình mới", 20, null, false)
    WakaTheme {
        ReaderTopBar(mangaTitle = "Đại chiến tinh túy", chapter = sampleChapter, onBack = {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun ReaderBottomBarNormalPreview() {
    val sampleChapter = Chapter("c12", "Vol. 1", "12", "Hành trình mới", 20, null, false)
    WakaTheme {
        ReaderBottomBar(
            chapter = sampleChapter,
            currentPage = 3,
            totalPages = 20,
            onSeek = {},
            canGoPrev = true,
            canGoNext = true,
            panel = ReaderPanel.None,
            brightness = 0.8f,
            onPrev = {},
            onNext = {},
            onOpenDrawer = {},
            onToggleBrightnessPanel = {},
            onOpenSettings = {},
            onBrightnessChange = {},
            onBrightnessChangeFinished = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun ReaderBottomBarBrightnessPreview() {
    val sampleChapter = Chapter("c12", "Vol. 1", "12", "Hành trình mới", 20, null, false)
    WakaTheme {
        ReaderBottomBar(
            chapter = sampleChapter,
            currentPage = 3,
            totalPages = 20,
            onSeek = {},
            canGoPrev = true,
            canGoNext = true,
            panel = ReaderPanel.Brightness,
            brightness = 0.6f,
            onPrev = {},
            onNext = {},
            onOpenDrawer = {},
            onToggleBrightnessPanel = {},
            onOpenSettings = {},
            onBrightnessChange = {},
            onBrightnessChangeFinished = {},
        )
    }
}