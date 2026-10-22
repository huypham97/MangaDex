package com.waka.comic.core.follow

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Sự kiện follow đã được SERVER xác nhận (chỉ phát sau khi API thành công). */
sealed interface FollowEvent {
    data class Followed(val mangaId: String) : FollowEvent
    data class Unfollowed(val mangaId: String) : FollowEvent
}

/** Phía đọc: màn nào quan tâm (vd. Tủ truyện) thu [events]. Không có collector thì sự kiện bị bỏ (không treo, không crash). */
interface FollowEvents {
    val events: SharedFlow<FollowEvent>
}

/**
 * Cài đặt singleton: `replay = 0` (không phát lại sự kiện cũ cho collector đến muộn) và `extraBufferCapacity = 16`
 * với `DROP_OLDEST` để [emit] không bao giờ chặn người phát. Chỉ [FollowRepositoryImpl] gọi [emit].
 */
@Singleton
class FollowEventBus @Inject constructor() : FollowEvents {
    private val _events = MutableSharedFlow<FollowEvent>(
        replay = 0,
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val events: SharedFlow<FollowEvent> = _events.asSharedFlow()

    fun emit(event: FollowEvent) {
        _events.tryEmit(event)
    }
}