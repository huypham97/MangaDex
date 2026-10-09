package com.huypq.mangadex

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.huypq.mangadex.app.MangaDexApp
import com.huypq.mangadex.core.designsystem.MangaDexTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * The app's single Activity. It installs edge-to-edge window styling and sets the root Compose
 * content. All screens, navigation, and dependency injection start from here.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Let content draw behind the system bars; keep the icons light over the dark background.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            MangaDexTheme {
                MangaDexApp()
            }
        }
    }
}
