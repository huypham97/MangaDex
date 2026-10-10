package com.waka.comic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.waka.comic.app.AppRoot
import com.waka.comic.core.designsystem.theme.WakaTheme
import dagger.hilt.android.AndroidEntryPoint

/** Activity duy nhất của app (single-activity + Compose). */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WakaTheme {
                AppRoot()
            }
        }
    }
}
