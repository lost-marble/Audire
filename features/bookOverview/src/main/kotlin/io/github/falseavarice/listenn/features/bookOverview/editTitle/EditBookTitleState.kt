package io.github.falseavarice.listenn.features.bookOverview.editTitle

import io.github.falseavarice.listenn.core.data.BookId

internal data class EditBookTitleState(
  val title: String,
  val bookId: BookId,
) {

  val confirmButtonEnabled: Boolean = title.trim().isNotEmpty()
}
