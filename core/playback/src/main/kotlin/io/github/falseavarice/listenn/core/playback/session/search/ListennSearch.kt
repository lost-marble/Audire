package io.github.falseavarice.listenn.core.playback.session.search

data class ListennSearch(
  val query: String? = null,
  val mediaFocus: String? = null,
  val album: String? = null,
  val artist: String? = null,
)
