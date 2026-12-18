package io.github.falseavarice.listenn.features.bookOverview.bottomSheet

import io.github.falseavarice.listenn.core.data.BookId

interface BottomSheetItemViewModel {

  suspend fun items(bookId: BookId): List<BottomSheetItem>
  suspend fun onItemClick(
    bookId: BookId,
    item: BottomSheetItem,
  )
}
