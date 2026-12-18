package io.github.falseavarice.audire.core.playback.session.search

data class AudireSearch(
  val query: String? = null,
  val mediaFocus: String? = null,
  val album: String? = null,
  val artist: String? = null,
)
