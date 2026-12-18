package io.github.falseavarice.listenn.core.scanner

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import androidx.core.graphics.scale
import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.core.data.Book
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.repo.BookRepository
import io.github.falseavarice.listenn.core.logging.api.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.uuid.Uuid

@Inject
public class CoverSaver
internal constructor(
  private val repo: BookRepository,
  private val context: Context,
) {

  @IgnorableReturnValue
  public suspend fun save(
    bookId: BookId,
    cover: Bitmap,
  ): Boolean = setBookCover(bookId = bookId) { file ->
    val preferredSize = 1920
    val bitmap = if (max(cover.width, cover.height) > preferredSize) {
      cover.scale(preferredSize, preferredSize)
    } else {
      cover
    }
    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 70, it) }
  }

  @IgnorableReturnValue
  internal suspend fun setBookCover(
    cover: File? = null,
    bookId: BookId,
    scannedBook: Book? = null,
    write: suspend (File) -> Boolean = { true },
  ): Boolean = withContext(Dispatchers.IO) {
    var candidate = cover
    var committed = false
    try {
      val file = cover ?: File(context.filesDir, "bookCovers").let { folder ->
        if (!folder.isDirectory && !folder.mkdirs() && !folder.isDirectory) return@withContext false
        File(folder, "${Uuid.random()}.png")
      }
      candidate = file
      if (!write(file) || file.length() == 0L) return@withContext false
      // Copied and embedded artwork may be corrupt even when the provider returned bytes.
      if (scannedBook != null) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(file)) { decoder, _, _ ->
          decoder.setTargetSize(1, 1)
        }.recycle()
      }
      ensureActive()
      withContext(NonCancellable) {
        var previous: File? = null
        var accepted = false
        repo.updateBook(bookId) { current ->
          if (!current.isActive || (scannedBook != null && current.cover != scannedBook.content.cover)) {
            current
          } else {
            previous = current.cover
            accepted = true
            current.copy(cover = file)
          }
        }
        // The transform runs before Room commits. Only retire the old file after the write returns.
        committed = accepted
        if (committed) previous?.takeIf { it != file }?.discard()
      }
      committed
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Logger.w(e, "Could not save cover for $bookId")
      false
    } finally {
      if (!committed) candidate?.discard()
    }
  }

  private fun File.discard() {
    try {
      if (exists() && !delete()) Logger.w("Could not delete unused cover $this")
    } catch (e: SecurityException) {
      Logger.w(e, "Could not delete unused cover $this")
    }
  }
}
