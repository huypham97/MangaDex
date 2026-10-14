package com.waka.comic.core.common

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri

/**
 * Mở [url] bằng Chrome Custom Tab ngay trong luồng của app: đóng tab thì quay về đúng màn trước.
 * Chỉ mở http/https; không có trình duyệt hỗ trợ Custom Tab thì dùng `ACTION_VIEW` thường.
 */
fun Context.openCustomTab(url: String) {
    val uri = runCatching { url.toUri() }.getOrNull() ?: return
    if (uri.scheme != "http" && uri.scheme != "https") return
    try {
        CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setColorScheme(CustomTabsIntent.COLOR_SCHEME_DARK)
            .build()
            .launchUrl(this, uri)
    } catch (_: ActivityNotFoundException) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            // Không có trình duyệt nào: bỏ qua.
        }
    }
}