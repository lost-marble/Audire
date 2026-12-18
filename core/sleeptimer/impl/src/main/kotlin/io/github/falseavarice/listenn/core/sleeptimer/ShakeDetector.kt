package io.github.falseavarice.listenn.core.sleeptimer

interface ShakeDetector {

  /**
   * This function returns once a shake was detected
   */
  suspend fun detect()
}
