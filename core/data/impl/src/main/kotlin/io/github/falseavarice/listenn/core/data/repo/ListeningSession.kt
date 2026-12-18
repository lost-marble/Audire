package io.github.falseavarice.listenn.core.data.repo

import android.os.SystemClock
import io.github.falseavarice.listenn.core.data.BookId
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal data class ListeningClock(
  val elapsedMs: Long = SystemClock.elapsedRealtime(),
  val instant: Instant = Instant.now(),
  val zone: ZoneId = ZoneId.systemDefault(),
)

// Called in event order on the statistics repository's worker. Keep sub-second time per book.
internal class ListeningSession(
  private val record: suspend (BookId, LocalDate, Long) -> Unit,
) {
  private val remainder = mutableMapOf<BookId, Long>()
  private var active: BookId? = null
  private var started: ListeningClock? = null

  suspend fun change(
    bookId: BookId?,
    now: ListeningClock,
  ) {
    if (active == bookId) return
    try {
      checkpoint(now)
    } finally {
      // A storage failure must not charge subsequent listening or idle time to the old book.
      active = bookId
      started = if (bookId == null) null else now
    }
  }

  fun reset(now: ListeningClock) {
    remainder.clear()
    if (active != null) started = now
  }

  suspend fun checkpoint(now: ListeningClock) {
    val id = active ?: return
    val start = started ?: return
    var remaining = now.elapsedMs - start.elapsedMs
    if (remaining <= 0) return
    var cursor = start.instant.atZone(start.zone)
    while (remaining > 0) {
      val day = cursor.toLocalDate()
      val nextMonth = day.withDayOfMonth(1).plusMonths(1).atStartOfDay(start.zone)
      val span = minOf(remaining, nextMonth.toInstant().toEpochMilli() - cursor.toInstant().toEpochMilli())
      val millis = (remainder[id] ?: 0L) + span
      if (millis >= 1000) record(id, day, millis / 1000)
      remainder[id] = millis % 1000
      remaining -= span
      cursor = nextMonth
    }
    started = now
  }
}
