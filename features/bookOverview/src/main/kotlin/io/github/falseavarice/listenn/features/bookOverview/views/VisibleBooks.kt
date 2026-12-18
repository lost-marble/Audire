package io.github.falseavarice.listenn.features.bookOverview.views

import androidx.compose.runtime.State
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.features.bookOverview.overview.BookOverviewCategory
import io.github.falseavarice.listenn.features.bookOverview.overview.BookOverviewItemViewState

// Shared by list and grid. Playback ticks update row state without rebuilding the lazy layout's items.
internal class VisibleBooks(
  books: Map<BookOverviewCategory, Map<BookId, State<BookOverviewItemViewState>>>,
  hiddenId: BookId?,
) {
  val groups = if (hiddenId == null) books else books.mapValues { (_, group) ->
    if (hiddenId in group) group - hiddenId else group
  }
  val count = groups.values.sumOf { it.size }

  fun items(category: BookOverviewCategory?): List<Pair<BookId, State<BookOverviewItemViewState>>> =
    if (category == null) groups.values.flatMap { it.toList() } else groups[category]?.toList().orEmpty()
}
