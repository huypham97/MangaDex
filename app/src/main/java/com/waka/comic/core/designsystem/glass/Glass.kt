package com.waka.comic.core.designsystem.glass

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Hiệu ứng "kính mờ" kiểu thanh điều hướng Netflix/iOS, không cần thư viện ngoài:
 *  - [glassSource] ghi lại hình ảnh của nội dung phía dưới vào một [GraphicsLayer];
 *  - [glassBackdrop] (đặt trên thanh nổi) vẽ lại bản ghi đó, làm mờ bằng `RenderEffect` (API 31+), rồi phủ lớp tint.
 * Dưới API 31 không có blur nên chỉ phủ tint đặc hơn.
 *
 * [CẦN CHỐT: chưa build/chạy thật. Nếu muốn blur chuẩn hơn (lấy mẫu vượt mép dưới thanh), có thể thay bằng thư viện Haze
 *  khi đã chốt phiên bản tương thích Kotlin/Compose của project.]
 */
@Stable
class GlassState internal constructor(
    internal val source: GraphicsLayer,
    internal val blurred: GraphicsLayer,
    internal val blurRadiusPx: Float,
)

@Composable
fun rememberGlassState(blurRadius: Dp = 24.dp): GlassState {
    val source = rememberGraphicsLayer()
    val blurred = rememberGraphicsLayer()
    val radiusPx = with(LocalDensity.current) { blurRadius.toPx() }
    return remember(source, blurred, radiusPx) { GlassState(source, blurred, radiusPx) }
}

/** Đặt lên vùng nội dung nằm dưới thanh kính (thanh phải là phần tử vẽ SAU vùng này, ở góc trên-trái của nó). */
fun Modifier.glassSource(state: GlassState): Modifier = drawWithContent {
    state.source.record { this@drawWithContent.drawContent() }
    drawLayer(state.source)
}

/**
 * Nền kính cho thanh nổi. [progress] (0..1) đọc ở giai đoạn vẽ nên đổi khi cuộn không gây recompose:
 * 0 → trong suốt hoàn toàn, 1 → kính đầy đủ. Thanh phải nằm ở y = 0 so với vùng [glassSource].
 */
fun Modifier.glassBackdrop(
    state: GlassState,
    progress: () -> Float,
    tint: Color,
    borderColor: Color = Color.White.copy(alpha = 0.10f),
): Modifier = drawBehind {
    val p = progress().coerceIn(0f, 1f)
    if (p <= 0f) return@drawBehind

    val blurSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    if (blurSupported) {
        state.blurred.renderEffect = BlurEffect(state.blurRadiusPx, state.blurRadiusPx, TileMode.Clamp)
        state.blurred.clip = true
        state.blurred.alpha = p
        state.blurred.record { drawLayer(state.source) }
        clipRect { drawLayer(state.blurred) }
    }

    val tintAlpha = if (blurSupported) tint.alpha else tint.alpha.coerceAtLeast(0.9f)
    drawRect(tint.copy(alpha = tintAlpha * p))
    drawLine(
        color = borderColor.copy(alpha = borderColor.alpha * p),
        start = Offset(0f, size.height),
        end = Offset(size.width, size.height),
        strokeWidth = 1.dp.toPx(),
    )
}
