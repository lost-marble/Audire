package io.github.falseavarice.listenn.core.playback.playstate

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.data.BookId
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

@SingleIn(AppScope::class)
@Inject
class PlayStateManager {

  data class QueueTransition(val previous: BookId, val target: BookId)

  val queueTransitions: SharedFlow<QueueTransition>
    field = MutableSharedFlow<QueueTransition>(extraBufferCapacity = 1)

  internal suspend fun queueAdvanced(previous: BookId, target: BookId) {
    queueTransitions.emit(QueueTransition(previous, target))
  }

  val playStateFlow: StateFlow<PlayState>
    field = MutableStateFlow(PlayState.Paused)

  var playState: PlayState
    set(value) {
      playStateFlow.value = value
    }
    get() = playStateFlow.value

  enum class PlayState {
    Playing,
    Paused,
  }
}
