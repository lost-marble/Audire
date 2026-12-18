package io.github.falseavarice.listenn.core.playback.player

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SeekTargetTest {
  private val durations = listOf(1_000L, 2_000L, 3_000L, 4_000L)

  private fun skip(index: Int, position: Long, delta: Long) =
    seekTarget(index, position, delta, durations.size) { durations[it] }

  @Test
  fun `clamps overshoots to the book boundaries`() {
    assertEquals(SeekTarget(0, 0), skip(3, 2_000, -30_000))
    assertEquals(SeekTarget(3, 4_000), skip(1, 500, 30_000))
    assertEquals(SeekTarget(3, 4_000), skip(3, 3_500, 1_000))
  }

  @Test
  fun `exact boundaries land on the next mark and skips are reversible`() {
    assertEquals(SeekTarget(2, 0), skip(0, 500, 2_500))
    assertEquals(SeekTarget(3, 500), skip(0, 500, 6_000))
    assertEquals(SeekTarget(0, 500), skip(3, 500, -6_000))
    assertNull(seekTarget(0, 500, 6_000, 4) { if (it == 1) null else durations[it] })
  }
}
