package io.github.falseavarice.audire.core.sleeptimer

import androidx.datastore.core.DataStore
import dev.zacsweers.metro.Inject
import io.github.falseavarice.audire.core.data.BookId
import io.github.falseavarice.audire.core.data.repo.BookmarkRepo
import io.github.falseavarice.audire.core.data.store.CurrentBookStore
import io.github.falseavarice.audire.core.playback.CurrentBookResolver
import kotlinx.coroutines.flow.first

@Inject
class CreateBookmarkAtCurrentPosition(
  private val bookmarkRepo: BookmarkRepo,
  private val currentBookResolver: CurrentBookResolver,
  @CurrentBookStore
  private val currentBookStore: DataStore<BookId?>,
) {

  suspend fun create() {
    val currentBookId = currentBookStore.data.first() ?: return
    val currentBook = currentBookResolver.book(currentBookId) ?: return
    bookmarkRepo.addBookmarkAtBookPosition(
      book = currentBook,
      title = null,
      setBySleepTimer = true,
    )
  }
}
