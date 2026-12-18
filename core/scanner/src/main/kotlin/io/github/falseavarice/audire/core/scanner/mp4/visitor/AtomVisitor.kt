package io.github.falseavarice.audire.core.scanner.mp4.visitor

import androidx.media3.common.util.ParsableByteArray
import io.github.falseavarice.audire.core.scanner.mp4.Mp4ChpaterExtractorOutput

internal interface AtomVisitor {
  val path: List<String>

  fun visit(
    buffer: ParsableByteArray,
    parseOutput: Mp4ChpaterExtractorOutput,
  )
}
