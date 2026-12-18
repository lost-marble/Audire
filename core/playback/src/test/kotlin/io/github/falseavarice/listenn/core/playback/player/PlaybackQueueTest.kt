package io.github.falseavarice.listenn.core.playback.player

import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.EndOfBookBehavior
import io.github.falseavarice.listenn.core.data.repo.BookQueueRepository
import io.github.falseavarice.listenn.core.playback.MemoryDataStore
import io.github.falseavarice.listenn.core.playback.playstate.PlayStateManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PlaybackQueueTest {
  private val previous = BookId("finished")
  private val next = BookId("next")
  private val current = MemoryDataStore<BookId?>(previous)
  private val behavior = MemoryDataStore(EndOfBookBehavior.ContinueQueue)
  private val repository = mockk<BookQueueRepository>(relaxed = true) {
    coEvery { peekNext() } returns next
  }
  private val queue = PlaybackQueue(repository, behavior, current, PlayStateManager())

  @Test
  fun `background advancement waits for playback before consuming a book`() = runTest {
    assertEquals(next, queue.nextAfter(previous))
    assertEquals(previous, current.data.first())
    coVerify(exactly = 0) { repository.removeFromQueue(any()) }
    queue.started(previous, next)
    assertEquals(next, current.data.first())
    coVerify(exactly = 1) { repository.removeFromQueue(setOf(next)) }
  }

  @Test
  fun `disabled autoplay and stale completions cannot change the selection`() = runTest {
    behavior.updateData { EndOfBookBehavior.DoNothing }
    assertNull(queue.nextAfter(previous))
    behavior.updateData { EndOfBookBehavior.ContinueQueue }
    val newer = BookId("newer")
    current.updateData { newer }
    assertNull(queue.nextAfter(previous))
    queue.started(previous, next)
    assertEquals(newer, current.data.first())
  }
}
