package io.github.falseavarice.audire.features.bookOverview.editTitle

import io.github.falseavarice.audire.core.data.BookId

internal data class EditBookTitleState(
  val title: String,
  val bookId: BookId,
) {

  val confirmButtonEnabled: Boolean = title.trim().isNotEmpty()
}
