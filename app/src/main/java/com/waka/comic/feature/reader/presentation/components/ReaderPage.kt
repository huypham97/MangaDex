package com.waka.comic.feature.reader.presentation.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import coil.size.Dimension
import coil.size.Size
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaHomePanel

private val PlaceholderMinHeight = 320.dp

/**
 * Một ảnh trang, rộng bằng màn hình, cao theo tỉ lệ ảnh. Lỗi → khung + "Thử lại" cho riêng ảnh này (D14).
 *
 * Ảnh webtoon rất dài: nạp đúng bề rộng màn hình (không phóng to) và dùng RGB_565 (nửa bộ nhớ) để tránh vượt giới hạn
 * bitmap khi vẽ. [CẦN CHỐT: ảnh dài hơn ~40.000px vẫn có thể lỗi; khi đó cần cắt ảnh thành nhiều đoạn.]
 *
 * [onRetry] được gọi khi bấm Thử lại, để chương lấy lại at-home nếu URL đã hết hạn (D4).
 */
@Composable
fun ReaderPage(
    url: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    fitScreen: Boolean = false,
) {
    val context = LocalContext.current
    val widthPx =
        with(LocalDensity.current) { LocalConfiguration.current.screenWidthDp.dp.roundToPx() }
    var retryCount by remember(url) { mutableIntStateOf(0) }
    val request = remember(url, retryCount, widthPx) {
        ImageRequest.Builder(context)
            .data(url)
            .size(Size(widthPx, Dimension.Undefined))
            .bitmapConfig(Bitmap.Config.RGB_565)
            .setParameter("retry", retryCount)
            .build()
    }

    SubcomposeAsyncImage(
        model = request,
        contentDescription = null,
        contentScale = if (fitScreen) ContentScale.Fit else ContentScale.FillWidth,
        modifier = if (fitScreen) modifier.fillMaxSize() else modifier.fillMaxWidth(),
        loading = {
            Box(
                (if (fitScreen) Modifier.fillMaxSize() else Modifier
                    .fillMaxWidth()
                    .heightIn(min = PlaceholderMinHeight))
                    .background(WakaHomePanel),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    Modifier.size(28.dp),
                    color = WakaHomeAccent,
                    strokeWidth = 2.dp,
                )
            }
        },
        error = {
            Column(
                (if (fitScreen) Modifier.fillMaxSize() else Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp)).background(WakaHomePanel),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.reader_page_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = {
                    retryCount++
                    onRetry()
                }) { Text(stringResource(R.string.common_retry), color = WakaHomeAccent) }
            }
        },
    )
}