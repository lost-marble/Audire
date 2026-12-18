package io.github.falseavarice.listenn.features.bookOverview.internetCover

import androidx.datastore.core.DataStore
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.store.OnlineCoverEnabledStore
import io.github.falseavarice.listenn.features.bookOverview.bottomSheet.BottomSheetItem
import io.github.falseavarice.listenn.features.bookOverview.bottomSheet.BottomSheetItemViewModel
import io.github.falseavarice.listenn.features.bookOverview.di.BookOverviewScope
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.Navigator
import kotlinx.coroutines.flow.first

@SingleIn(BookOverviewScope::class)
@ContributesIntoSet(BookOverviewScope::class)
class InternetCoverViewModel(
  private val navigator: Navigator,
  @OnlineCoverEnabledStore
  private val onlineCoverEnabledStore: DataStore<Boolean>,
) : BottomSheetItemViewModel {

  override suspend fun items(bookId: BookId): List<BottomSheetItem> {
    val isEnabled = onlineCoverEnabledStore.data.first()
    return if (isEnabled) {
      listOf(BottomSheetItem.InternetCover)
    } else {
      emptyList()
    }
  }

  override suspend fun onItemClick(
    bookId: BookId,
    item: BottomSheetItem,
  ) {
    if (item == BottomSheetItem.InternetCover) {
      navigator.goTo(Destination.CoverFromInternet(bookId))
    }
  }
}
