package com.huypq.mangadex

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point. [HiltAndroidApp] tells Hilt to generate the app-level dependency
 * graph at build time, so other classes can be injected with `@Inject`.
 */
@HiltAndroidApp
class MangaDexApplication : Application()
