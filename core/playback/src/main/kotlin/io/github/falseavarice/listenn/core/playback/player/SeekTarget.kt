package io.github.falseavarice.listenn.core.playback.player

internal data class SeekTarget(val index: Int, val positionMs: Long)

// Media3 treats each chapter mark as a separate clipped item. Only visit marks crossed by this skip.
internal fun seekTarget(
  index: Int,
  positionMs: Long,
  deltaMs: Long,
  itemCount: Int,
  durationMs: (Int) -> Long?,
): SeekTarget? {
  if (index !in 0 until itemCount || positionMs < 0) return null
  var item = index
  var offset = positionMs + deltaMs
  while (offset < 0) {
    if (item == 0) return SeekTarget(0, 0)
    item--
    offset += durationMs(item)?.takeIf { it >= 0 } ?: return null
  }
  if (deltaMs <= 0) return SeekTarget(item, offset)
  while (true) {
    val duration = durationMs(item)?.takeIf { it >= 0 } ?: return null
    if (offset < duration) return SeekTarget(item, offset)
    if (item == itemCount - 1) return SeekTarget(item, duration)
    offset -= duration
    item++
  }
}
