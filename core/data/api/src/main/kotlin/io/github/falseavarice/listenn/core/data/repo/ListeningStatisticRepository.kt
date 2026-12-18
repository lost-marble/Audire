package io.github.falseavarice.listenn.core.data.repo

import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.BookStatistic
import io.github.falseavarice.listenn.core.data.ImportResult
import io.github.falseavarice.listenn.core.data.MonthlyStatistic
import io.github.falseavarice.listenn.core.data.StatisticsSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

public interface ListeningStatisticRepository {

  public fun getMonthlyStatistics(): Flow<List<MonthlyStatistic>>

  public fun getBookStatistics(): Flow<List<BookStatistic>>

  public fun getTotalListeningTimeSeconds(): Flow<Long>

  public fun getStatisticsSummary(): StateFlow<StatisticsSummary?>

  public fun onPlaybackChanged(
    bookId: BookId?,
    stopped: Boolean,
  )

  public fun onAppVisibilityChanged(visible: Boolean)

  public suspend fun recordListeningTime(
    bookId: BookId?,
    bookTitle: String,
    seconds: Long,
  )

  public suspend fun importSmartAudioBookPlayerXml(
    xmlContent: String,
    coverProvider: (suspend (rawPath: String, bookTitle: String) -> java.io.InputStream?)? = null,
  ): ImportResult

  public suspend fun clearStatistics()
}
