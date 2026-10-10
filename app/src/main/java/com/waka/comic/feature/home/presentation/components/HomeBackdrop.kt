package com.waka.comic.feature.home.presentation.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.waka.comic.core.designsystem.theme.WakaHomeBackground
import com.waka.comic.core.designsystem.theme.WakaTheme

val HomeBackdropHeight = 360.dp
private val BackdropBlurRadius = 24.dp

/**
 * Nền đỉnh trang chủ gồm 3 lớp chồng (từ dưới lên):
 *  1. ảnh banner đang hiển thị (đổi theo trang banner, chuyển mờ),
 *  2. lớp đen 50% kèm hiệu ứng background blur (ảnh bên dưới bị làm mờ),
 *  3. gradient tuyến tính đen, trong suốt → đặc ở đáy, để ảnh tan vào nền #000000.
 * Khi chưa có ảnh (đang tải/lỗi) chỉ còn nền đen.
 */
@Composable
fun HomeBackdrop(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    height: Dp = HomeBackdropHeight,
) {
    Box(modifier.fillMaxWidth().height(height).clipToBounds().background(WakaHomeBackground)) {
        // Lớp 1: ảnh banner.
        Crossfade(targetState = imageUrl, label = "homeBackdrop") { url ->
            if (url != null) {
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    // Lớp 2 có hiệu ứng background blur: làm mờ ảnh nằm dưới lớp đen 50%.
                    // Modifier.blur chỉ có tác dụng từ API 31+; thấp hơn thì ảnh giữ nguyên (không mờ).
                    modifier = Modifier.fillMaxSize().blur(BackdropBlurRadius, BlurredEdgeTreatment.Unbounded),
                )
            }
        }
        // Lớp 2: đen 50%.
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))
        // Lớp 3: tan dần về đen đặc.
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.Transparent, WakaHomeBackground)),
            ),
        )
    }
}

@Preview
@Composable
private fun HomeBackdropPreview() {
    WakaTheme {
        HomeBackdrop(
            imageUrl = "https://example.com/banner.jpg",
        )
    }
}
