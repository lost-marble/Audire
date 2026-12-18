package io.github.falseavarice.audire.features.bookOverview.bottomSheet

import io.github.falseavarice.audire.core.data.BookId

interface BottomSheetItemViewModel {

  suspend fun items(bookId: BookId): List<BottomSheetItem>
  suspend fun onItemClick(
    bookId: BookId,
    item: BottomSheetItem,
  )
}
