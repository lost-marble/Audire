package io.github.falseavarice.listenn.core.scanner

import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.core.data.Chapter
import io.github.falseavarice.listenn.core.data.ChapterId
import io.github.falseavarice.listenn.core.data.isAudioFile
import io.github.falseavarice.listenn.core.data.repo.ChapterRepo
import io.github.falseavarice.listenn.core.data.repo.getOrPut
import io.github.falseavarice.listenn.core.data.resolveChapterName
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFile
import io.github.falseavarice.listenn.core.documentfile.nameWithoutExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.time.Instant

internal data class ChapterParseResult(
  val chapters: List<Chapter>,
  val firstChapterMetadata: Metadata?,
)

@Inject
internal class ChapterParser(
  private val chapterRepo: ChapterRepo,
  private val mediaAnalyzer: MediaAnalyzer,
) {

  suspend fun parse(documentFile: CachedDocumentFile): ChapterParseResult = coroutineScope {
    fun collectAudioFiles(file: CachedDocumentFile): List<CachedDocumentFile> {
      if (file.isAudioFile()) return listOf(file)
      if (file.isDirectory) return file.childrenForScan().flatMap { collectAudioFiles(it) }
      return emptyList()
    }

    val audioFiles = collectAudioFiles(documentFile)
    if (audioFiles.isEmpty()) {
      return@coroutineScope ChapterParseResult(emptyList(), null)
    }

    val parsedList = audioFiles.map { file ->
      async(Dispatchers.IO) {
        val id = ChapterId(file.uri)
        val modified = Instant.ofEpochMilli(file.lastModified)
        val size = file.length
        var parsedMeta: Metadata? = null
        val chapter = chapterRepo.getOrPut(
          id = id,
          lastModified = modified,
          fileSize = size,
        ) {
          val metaData = mediaAnalyzer.analyze(file) ?: return@getOrPut null
          parsedMeta = metaData
          Chapter(
            id = id,
            duration = metaData.duration,
            fileLastModified = modified,
            name = resolveChapterName(
              title = metaData.title,
              album = metaData.album,
              fileName = file.nameWithoutExtension(),
              author = metaData.artist,
            ),
            markData = metaData.chapters,
            fileSize = size,
          )
        }
        chapter?.let { it to parsedMeta }
      }
    }.awaitAll().filterNotNull()

    val chapters = parsedList.map { it.first }.sorted()
    val firstChapterId = chapters.firstOrNull()?.id
    val firstChapterMetadata = parsedList.firstOrNull { it.first.id == firstChapterId }?.second

    ChapterParseResult(
      chapters = chapters,
      firstChapterMetadata = firstChapterMetadata,
    )
  }
}
