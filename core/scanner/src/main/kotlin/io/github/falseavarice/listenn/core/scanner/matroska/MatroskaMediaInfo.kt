package io.github.falseavarice.listenn.core.scanner.matroska

import io.github.falseavarice.listenn.core.data.MarkData

internal data class MatroskaMediaInfo(
  val album: String? = null,
  val artist: String? = null,
  val title: String? = null,
  val chapters: List<MarkData> = emptyList(),
)
