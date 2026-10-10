package com.waka.comic.app

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.waka.comic.R
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.waka.comic.app.navigation.AppNavHost
import com.waka.comic.core.session.AuthEvent
import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/** Phơi `authState` cho Compose; không chứa logic khác. */
@HiltViewModel
class AppViewModel @Inject constructor(sessionManager: SessionManager) : ViewModel() {
    val authState: StateFlow<AuthState> = sessionManager.authState
    val authEvents: SharedFlow<AuthEvent> = sessionManager.authEvents
}

/**
 * Gốc của UI: quan sát `authState` và truyền xuống navigation. `Unknown` được xử lý trong từng AuthGate
 * (tab Trang chủ là public nên không phải chờ khởi tạo phiên).
 */
@Composable
fun AppRoot(viewModel: AppViewModel = hiltViewModel()) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    // PBI-04: phiên hết hạn → báo người dùng. [CẦN CHỐT: kiểu hiển thị (Toast/Snackbar/dialog) – chưa có design.]
    val context = LocalContext.current
    val expiredMessage = stringResource(R.string.error_session_expired)
    LaunchedEffect(viewModel) {
        viewModel.authEvents.collect { event ->
            when (event) {
                AuthEvent.SessionExpired -> Toast.makeText(context, expiredMessage, Toast.LENGTH_LONG).show()
            }
        }
    }
    AppNavHost(navController = navController, authState = authState)
}
