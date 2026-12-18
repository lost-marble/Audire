package io.github.falseavarice.listenn.features.bookOverview.overview

import androidx.compose.runtime.Immutable
import io.github.falseavarice.listenn.core.data.Book
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.logging.api.Logger
import io.github.falseavarice.listenn.core.ui.formatTime

@Immutable
data class BookOverviewItemViewState(
  val name: String,
  val author: String?,
  val cover: String?,
  val progress: Float,
  val id: BookId,
  val remainingTime: String,
)

internal fun Book.toItemViewState(completionThreshold: Int = 30): BookOverviewItemViewState {
  val isCompleted = categorizeByStatus(completionThreshold) == BookOverviewCategory.COMPLETED
  return BookOverviewItemViewState(
    name = content.name,
    author = content.author,
    cover = content.coverUrl,
    id = id,
    progress = if (isCompleted) 1F else progress(),
    remainingTime = if (isCompleted) formatTime(0L) else formatTime(duration - position),
  )
}

private fun Book.progress(): Float {
  val globalPosition = position
  val totalDuration = duration
  val progress = globalPosition.toFloat() / totalDuration.toFloat()
  if (progress < 0F) {
    Logger.w("Couldn't determine progress for book=$this")
  }
  return progress.coerceIn(0F, 1F)
}
