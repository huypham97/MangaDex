package com.huypq.mangadex.core.common

import javax.inject.Qualifier

/**
 * Marks the single application-lifetime [kotlinx.coroutines.CoroutineScope].
 *
 * Use this qualifier instead of letting each class build its own scope: one shared scope means one
 * lifetime for all work that has to outlive a screen, it is cancelled once when the process dies,
 * and injecting it makes "this work outlives the UI" explicit at the injection site.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
