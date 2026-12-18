package io.github.falseavarice.audire.features.bookOverview.fileCover

import android.net.Uri
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.audire.core.data.BookId
import io.github.falseavarice.audire.features.bookOverview.bottomSheet.BottomSheetItem
import io.github.falseavarice.audire.features.bookOverview.bottomSheet.BottomSheetItemViewModel
import io.github.falseavarice.audire.features.bookOverview.di.BookOverviewScope
import io.github.falseavarice.audire.navigation.Destination
import io.github.falseavarice.audire.navigation.Navigator

@SingleIn(BookOverviewScope::class)
@ContributesIntoSet(BookOverviewScope::class)
class FileCoverViewModel(private val navigator: Navigator) : BottomSheetItemViewModel {

  private var bookId: BookId? = null

  override suspend fun items(bookId: BookId): List<BottomSheetItem> {
    return listOf(BottomSheetItem.FileCover)
  }

  override suspend fun onItemClick(
    bookId: BookId,
    item: BottomSheetItem,
  ) {
    if (item == BottomSheetItem.FileCover) {
      this.bookId = bookId
    }
  }

  fun onImagePicked(uri: Uri) {
    val bookId = bookId ?: return
    navigator.goTo(Destination.EditCover(bookId, uri))
  }
}
