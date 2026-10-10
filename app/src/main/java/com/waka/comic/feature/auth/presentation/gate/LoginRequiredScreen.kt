package com.waka.comic.feature.auth.presentation.gate

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.waka.comic.R

/** Test tag cho UI test. */
const val LOGIN_REQUIRED_TAG = "login_required_screen"

/**
 * Màn "Yêu cầu đăng nhập" (PBI-20) – PLACEHOLDER: nội dung, hình minh hoạ và CTA chưa có design
 * (Missing UI). Hành vi đã chốt: chạm vào màn → sang Login. Có thêm nút CTA để dễ thấy/dễ truy cập.
 * [CẦN CHỐT: design màn này; Tủ truyện và Cá nhân có dùng mô tả khác nhau không.]
 */
@Composable
fun LoginRequiredScreen(
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(onClick = onNavigateToLogin)
            .padding(24.dp)
            .testTag(LOGIN_REQUIRED_TAG),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.gate_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.gate_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onNavigateToLogin) {
            Text(stringResource(R.string.gate_cta))
        }
    }
}
