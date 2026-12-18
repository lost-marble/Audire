package io.github.falseavarice.listenn.core.playback

import androidx.datastore.core.DataStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.data.Book
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.repo.BookRepository
import io.github.falseavarice.listenn.core.data.store.CurrentBookStore
import io.github.falseavarice.listenn.core.featureflag.ExperimentalPlaybackPersistenceQualifier
import io.github.falseavarice.listenn.core.featureflag.FeatureFlag
import kotlinx.coroutines.flow.first

@SingleIn(AppScope::class)
@Inject
class CurrentBookResolver(
  private val bookRepository: BookRepository,
  private val playerController: PlayerController,
  @CurrentBookStore
  private val currentBookStore: DataStore<BookId?>,
  @ExperimentalPlaybackPersistenceQualifier
  private val experimentalPlaybackPersistenceFeatureFlag: FeatureFlag<Boolean>,
) {

  suspend fun currentBook(): Book? {
    val bookId = currentBookStore.data.first() ?: return null
    return book(bookId)
  }

  suspend fun book(bookId: BookId): Book? {
    val book = bookRepository.get(bookId) ?: return null
    if (!experimentalPlaybackPersistenceFeatureFlag.get()) {
      return book
    }
    val livePosition = playerController.livePlaybackState(bookId) ?: return book
    if (livePosition.bookId != book.id || livePosition.chapterId !in book.content.chapters) return book
    return book.update {
      it.copy(
        currentChapter = livePosition.chapterId,
        positionInChapter = livePosition.positionMs,
      )
    }
  }
}
