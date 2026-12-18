package io.github.falseavarice.listenn.core.playback.player

import androidx.datastore.core.DataStore
import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.EndOfBookBehavior
import io.github.falseavarice.listenn.core.data.repo.BookQueueRepository
import io.github.falseavarice.listenn.core.data.store.CurrentBookStore
import io.github.falseavarice.listenn.core.data.store.EndOfBookBehaviorStore
import io.github.falseavarice.listenn.core.playback.playstate.PlayStateManager
import kotlinx.coroutines.flow.first

@Inject
class PlaybackQueue(
  private val queue: BookQueueRepository,
  @EndOfBookBehaviorStore private val behavior: DataStore<EndOfBookBehavior>,
  @CurrentBookStore private val currentBook: DataStore<BookId?>,
  private val playState: PlayStateManager,
) {
  internal suspend fun nextAfter(finished: BookId): BookId? {
    if (behavior.data.first() != EndOfBookBehavior.ContinueQueue) return null
    if (currentBook.data.first() != finished) return null
    return queue.peekNext()
  }

  internal suspend fun started(previous: BookId, target: BookId) {
    // A newer selection or a reordered queue must never be overwritten by a late callback.
    val selected = currentBook.updateData { if (it == previous) target else it }
    if (selected == target && previous != target) playState.queueAdvanced(previous, target)
    queue.removeFromQueue(setOf(target))
  }
}
