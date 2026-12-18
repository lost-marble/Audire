package io.github.falseavarice.listenn.core.scanner

import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.folders.FolderType
import io.github.falseavarice.listenn.core.data.isAudioFile
import io.github.falseavarice.listenn.core.data.repo.BookContentRepo
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFile
import io.github.falseavarice.listenn.core.documentfile.walk
import io.github.falseavarice.listenn.core.logging.api.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

@Inject
internal class MediaScanner(
  private val contentRepo: BookContentRepo,
  private val chapterParser: ChapterParser,
  private val bookParser: BookParser,
  private val deviceHasPermissionBug: DeviceHasStoragePermissionBug,
) {

  suspend fun scan(folders: Map<FolderType, List<CachedDocumentFile>>) {
    val files = folders.flatMap { (folderType, files) ->
      files.flatMap { bookCandidates(it, folderType) }
    }
    // Prune only after a complete scan. A cancelled or aborted scan has no authoritative list.
    val playable = scanBooks(files, folders.values.flatten()) ?: return
    contentRepo.setAllInactiveExcept(playable)
  }

  suspend fun scanSource(
    file: CachedDocumentFile,
    type: FolderType,
  ): Int {
    return scanBooks(bookCandidates(file, type), listOf(file))?.size ?: 0
  }

  private fun bookCandidates(
    file: CachedDocumentFile,
    type: FolderType,
  ): List<CachedDocumentFile> {
    return when (type) {
      FolderType.SingleFile, FolderType.SingleFolder -> listOf(file)
      FolderType.Root -> file.childrenForScan()
      FolderType.Author -> file.childrenForScan().flatMap { author ->
        if (author.isFile) listOf(author) else author.childrenForScan()
      }
    }
  }

  private suspend fun scanBooks(
    files: List<CachedDocumentFile>,
    sources: List<CachedDocumentFile>,
  ): List<BookId>? {
    val probeFile = sources.findProbeFile()
    if (probeFile != null) {
      if (deviceHasPermissionBug.checkForBugAndSet(probeFile)) {
        Logger.w("Device has permission bug, aborting scan! Probed $probeFile")
        return null
      }
    }

    val concurrency = (Runtime.getRuntime().availableProcessors() * 2).coerceIn(4, 16)
    val semaphore = Semaphore(concurrency)
    return coroutineScope {
      files.distinctBy { it.uri }
        .map { file ->
          async(Dispatchers.IO) {
            semaphore.withPermit {
              scan(file)
            }
          }
        }
        .awaitAll()
        .filterNotNull()
    }
  }

  private fun List<CachedDocumentFile>.findProbeFile(): CachedDocumentFile? {
    return asSequence().flatMap { it.walk() }
      .firstOrNull { child ->
        child.isAudioFile() && child.uri.authority == "com.android.externalstorage.documents"
      }
  }

  private suspend fun scan(file: CachedDocumentFile): BookId? {
    val parseResult = chapterParser.parse(file)
    val chapters = parseResult.chapters
    if (chapters.isEmpty()) return null
    bookParser.parseAndStore(chapters, file, parseResult.firstChapterMetadata)
    return BookId(file.uri)
  }
}
