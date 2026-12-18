package io.github.falseavarice.listenn.core.scanner

import android.content.Context
import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.core.data.Book
import io.github.falseavarice.listenn.core.data.isImageFile
import io.github.falseavarice.listenn.core.data.toUri
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFileFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

@Inject
internal class CoverScanner(
  private val context: Context,
  private val coverSaver: CoverSaver,
  private val coverExtractor: CoverExtractor,
  private val documentFileFactory: CachedDocumentFileFactory,
) {

  suspend fun scan(books: List<Book>): Unit = coroutineScope {
    val concurrency = (Runtime.getRuntime().availableProcessors() * 2).coerceIn(4, 16)
    val semaphore = Semaphore(concurrency)
    books.map { book ->
      async(Dispatchers.IO) {
        semaphore.withPermit {
          findCoverForBook(book)
        }
      }
    }.awaitAll()
  }

  private suspend fun findCoverForBook(book: Book) {
    val coverFile = book.content.cover
    if (coverFile != null && coverFile.length() > 0L) {
      return
    }

    val foundOnDisc = findAndSaveCoverFromDisc(book)
    if (foundOnDisc) {
      return
    }

    scanForEmbeddedCover(book)
  }

  private suspend fun findAndSaveCoverFromDisc(book: Book): Boolean = withContext(Dispatchers.IO) {
    val documentFile = try {
      documentFileFactory.create(book.id.toUri())
    } catch (_: IllegalArgumentException) {
      null
    } ?: return@withContext false

    if (!documentFile.isDirectory) {
      return@withContext false
    }

    for (image in documentFile.children) {
      if (!image.isImageFile()) continue
      val saved = coverSaver.setBookCover(bookId = book.id, scannedBook = book) { file ->
        context.contentResolver.openInputStream(image.uri)?.use { input ->
          file.outputStream().use { output -> input.copyTo(output) > 0L }
        } ?: false
      }
      if (saved) return@withContext true
    }
    false
  }

  private suspend fun scanForEmbeddedCover(book: Book) {
    for (chapter in book.chapters.take(5)) {
      val saved = coverSaver.setBookCover(bookId = book.id, scannedBook = book) { file ->
        coverExtractor.extractCover(input = chapter.id.toUri(), outputFile = file)
      }
      if (saved) return
    }
  }
}
