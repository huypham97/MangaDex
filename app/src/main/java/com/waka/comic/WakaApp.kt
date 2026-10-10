package com.waka.comic

import android.app.Application
import com.waka.comic.feature.auth.domain.usecase.RestoreSessionUseCase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Application: khởi tạo Hilt và khôi phục phiên đăng nhập một lần khi process bắt đầu
 * (`SessionManager.init()` tự bảo đảm chỉ chạy 1 lần – D13).
 */
@HiltAndroidApp
class WakaApp : Application() {

    @Inject
    lateinit var restoreSession: RestoreSessionUseCase

    /** Scope gắn với vòng đời process; Application là chủ sở hữu rõ ràng (không dùng GlobalScope). */
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch { restoreSession() }
    }
}
