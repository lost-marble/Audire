package io.github.falseavarice.audire.features.playbackScreen

import dev.zacsweers.metro.Inject
import io.github.falseavarice.audire.core.playback.misc.Decibel
import java.text.DecimalFormat

@Inject
class VolumeGainFormatter {

  private val dbFormat = DecimalFormat("0.0 dB")

  fun format(gain: Decibel): String {
    return dbFormat.format(gain.value)
  }
}
