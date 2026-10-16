package com.waka.comic.feature.reader.presentation.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.provider.Settings
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Đặt độ sáng riêng cho cửa sổ Reader (không đổi cài đặt hệ thống). [brightness] null → theo hệ thống.
 * Rời màn hình thì trả về mặc định hệ thống.
 */
@Composable
fun ApplyScreenBrightness(brightness: Float?) {
    val activity = LocalContext.current.findActivity() ?: return
    DisposableEffect(activity, brightness) {
        val params = activity.window.attributes
        params.screenBrightness = brightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        activity.window.attributes = params
        onDispose {
            val reset = activity.window.attributes
            reset.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            activity.window.attributes = reset
        }
    }
}

/** Ẩn thanh trạng thái/điều hướng khi controls ẩn (chế độ immersive); hiện lại khi controls hiện hoặc rời màn hình. */
@Composable
fun ApplyImmersiveMode(hideSystemBars: Boolean) {
    val activity = LocalContext.current.findActivity() ?: return
    DisposableEffect(activity, hideSystemBars) {
        val controller =
            WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (hideSystemBars) controller.hide(WindowInsetsCompat.Type.systemBars())
        else controller.show(WindowInsetsCompat.Type.systemBars())
        onDispose { controller.show(WindowInsetsCompat.Type.systemBars()) }
    }
}

/** Độ sáng hiện tại của hệ thống (0..1) để làm giá trị ban đầu của slider khi chưa chỉnh lần nào. */
fun Context.systemBrightness(): Float = try {
    Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS) / 255f
} catch (_: Settings.SettingNotFoundException) {
    0.5f
}
