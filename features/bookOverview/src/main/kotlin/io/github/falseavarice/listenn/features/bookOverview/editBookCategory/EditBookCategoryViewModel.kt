package io.github.falseavarice.listenn.features.bookOverview.editBookCategory

import androidx.datastore.core.DataStore
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.repo.BookRepository
import io.github.falseavarice.listenn.core.data.store.CompletionThresholdStore
import io.github.falseavarice.listenn.core.playback.PlayerController
import io.github.falseavarice.listenn.core.playback.overlay
import io.github.falseavarice.listenn.features.bookOverview.bottomSheet.BottomSheetItem
import io.github.falseavarice.listenn.features.bookOverview.bottomSheet.BottomSheetItemViewModel
import io.github.falseavarice.listenn.features.bookOverview.di.BookOverviewScope
import io.github.falseavarice.listenn.features.bookOverview.overview.BookOverviewCategory
import io.github.falseavarice.listenn.features.bookOverview.overview.categorizeByStatus
import kotlinx.coroutines.flow.first

@SingleIn(BookOverviewScope::class)
@ContributesIntoSet(BookOverviewScope::class)
class EditBookCategoryViewModel(
  private val repo: BookRepository,
  private val player: PlayerController,
  @CompletionThresholdStore
  private val completionThresholdStore: DataStore<Int>,
) : BottomSheetItemViewModel {

  override suspend fun items(bookId: BookId): List<BottomSheetItem> {
    val persisted = repo.get(bookId) ?: return emptyList()
    val book = player.livePlaybackState(bookId)?.let { persisted.overlay(it) } ?: persisted
    val thresholdSeconds = completionThresholdStore.data.first()
    val isFinished = book.categorizeByStatus(thresholdSeconds) == BookOverviewCategory.COMPLETED
    return when {
      book.position == 0L && book.content.missingChapter == null -> listOf(BottomSheetItem.BookCategoryMarkAsCompleted)
      isFinished -> listOf(BottomSheetItem.BookCategoryMarkAsNotStarted)
      else -> listOf(
        BottomSheetItem.BookCategoryMarkAsNotStarted,
        BottomSheetItem.BookCategoryMarkAsCompleted,
      )
    }
  }

  override suspend fun onItemClick(
    bookId: BookId,
    item: BottomSheetItem,
  ) {
    val end = when (item) {
      BottomSheetItem.BookCategoryMarkAsCurrent,
      BottomSheetItem.BookCategoryMarkAsNotStarted,
      -> null
      BottomSheetItem.BookCategoryMarkAsCompleted -> repo.get(bookId)?.chapters?.lastOrNull() ?: return
      else -> return
    }

    player.unloadForProgressChange(bookId)
    repo.updateBook(bookId) { content ->
      if (end != null && end.id != content.chapters.last()) return@updateBook content
      content.copy(
        missingChapter = null,
        missingPositionMs = null,
        currentChapter = end?.id ?: content.chapters.first(),
        positionInChapter = end?.duration ?: if (item == BottomSheetItem.BookCategoryMarkAsCurrent) 1L else 0L,
      )
    }
  }
}
