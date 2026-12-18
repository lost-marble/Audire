package io.github.falseavarice.listenn.features.playbackScreen.view

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours

internal class PlaybackTimeTest {

  @Test
  fun adjustsRemainingTimeForPlaybackSpeed() {
    assertEquals(1.hours, 2.hours.atPlaybackSpeed(2F))
    assertEquals(4.hours, 2.hours.atPlaybackSpeed(0.5F))
  }
}
