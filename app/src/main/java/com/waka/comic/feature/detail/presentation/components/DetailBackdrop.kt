package com.waka.comic.feature.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.waka.comic.core.designsystem.theme.WakaHomeBackground
import com.waka.comic.core.designsystem.theme.WakaTheme

private val BackdropBlurRadius = 40.dp

/**
 * Nền bìa mờ phía sau phần đầu trang (cùng công thức nền Trang chủ): ảnh bìa + blur, lớp đen 50%, rồi tan về đen ở đáy.
 * Dùng `Modifier.blur` nên chỉ mờ từ API 31+; thấp hơn ảnh giữ nguyên nhưng vẫn có lớp đen che. Đặt trong `Box`
 * cha để `matchParentSize()` theo kích thước phần đầu.
 */
@Composable
fun DetailBackdrop(imageUrl: String?, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clipToBounds()
            .background(WakaHomeBackground)
    ) {
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(BackdropBlurRadius, BlurredEdgeTreatment.Unbounded),
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, WakaHomeBackground)),
                ),
        )
    }
}

@Preview
@Composable
private fun DetailBackdropPreview() {
    WakaTheme {
        DetailBackdrop(
            imageUrl = "https://example.com/backdrop.jpg",
        )
    }
}

