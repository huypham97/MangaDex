package com.waka.comic

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.waka.comic.app.AppRoot
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.feature.reader.presentation.components.ReaderVolumeKeys
import dagger.hilt.android.AndroidEntryPoint

/** Activity duy nhất của app (single-activity + Compose). */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val isVolume =
            event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || event.keyCode == KeyEvent.KEYCODE_VOLUME_UP
        val handler = ReaderVolumeKeys.handler
        if (isVolume && handler != null) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) handler(event.keyCode)
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            WakaTheme {
                AppRoot()
            }
        }
    }
}
