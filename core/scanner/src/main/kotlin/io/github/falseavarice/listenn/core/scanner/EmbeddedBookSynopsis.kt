package io.github.falseavarice.listenn.core.scanner

import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.core.data.ChapterId
import io.github.falseavarice.listenn.core.data.toUri
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFileFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Inject
public class EmbeddedBookSynopsis internal constructor(
  private val fileFactory: CachedDocumentFileFactory,
  private val mediaAnalyzer: MediaAnalyzer,
) {

  public suspend fun read(chapterId: ChapterId): String? = withContext(Dispatchers.IO) {
    mediaAnalyzer.analyze(fileFactory.create(chapterId.toUri()))?.synopsis
  }
}
