package com.waka.comic.feature.reader.presentation.components

import android.content.pm.ActivityInfo
import android.view.KeyEvent
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.waka.comic.feature.reader.presentation.components.ReaderVolumeKeys.handler

/** Giữ màn hình sáng khi đang ở Reader (D4: mặc định bật). Bỏ cờ khi tắt cài đặt hoặc rời Reader. */
@Composable
fun ApplyKeepScreenOn(enabled: Boolean) {
    val activity = LocalContext.current.findActivity() ?: return
    DisposableEffect(activity, enabled) {
        if (enabled) activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}

/** Khóa xoay: giữ hướng hiện tại (`SCREEN_ORIENTATION_LOCKED`). Rời Reader/tắt cài đặt thì trả về theo hệ thống. */
@Composable
fun ApplyOrientationLock(locked: Boolean) {
    val activity = LocalContext.current.findActivity() ?: return
    DisposableEffect(activity, locked) {
        if (locked) activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LOCKED
        onDispose { activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
    }
}

/**
 * Cầu nối phím âm lượng: `MainActivity.dispatchKeyEvent` hỏi [handler]; có handler thì nuốt phím (không hiện thanh âm lượng).
 * Chỉ Reader đăng ký và luôn gỡ khi rời màn hình.
 */
object ReaderVolumeKeys {
    @Volatile
    var handler: ((keyCode: Int) -> Unit)? = null
}

@Composable
fun ApplyVolumeKeys(enabled: Boolean, onPage: (next: Boolean) -> Unit) {
    val currentOnPage = rememberUpdatedState(onPage)
    DisposableEffect(enabled) {
        val mine: (Int) -> Unit =
            { code -> currentOnPage.value(code == KeyEvent.KEYCODE_VOLUME_DOWN) }
        if (enabled) handler = mine
        onDispose { if (handler == mine) handler = null }
    }
}