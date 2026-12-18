package io.github.falseavarice.listenn.core.data.repo.internals

import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.ListeningStatistic
import java.util.UUID

// Keep local document URIs out of shared XML. Unmatched imports keep their opaque key.
internal fun BookId.statisticsKey(): String = if (value.startsWith("listenn-stat:")) {
  value
} else {
  "listenn-stat:" + UUID.nameUUIDFromBytes(value.toByteArray())
}

internal fun ListeningStatistic.groupKey(): String = bookId?.statisticsKey() ?: "title:${bookTitle.statisticTitle()}"

internal fun List<ListeningStatistic>.latestStatistic(): ListeningStatistic = maxWith(
  compareBy<ListeningStatistic> { it.yearMonth }.thenBy { it.id },
)

public object SmartAudioBookPlayerXmlSerializer {

  public fun serialize(statistics: List<ListeningStatistic>): String {
    val grouped = statistics.groupBy { it.groupKey() }
    val sb = StringBuilder()
    sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?><root>\n")
    for ((_, stats) in grouped) {
      val latest = stats.latestStatistic()
      val bookTitle = latest.bookTitle
      sb.append("    <book")
      latest.bookId?.let { sb.append(" listennKey=\"").append(escapeXml(it.statisticsKey())).append("\"") }
      sb.append(">\n")
      sb.append("        <path>").append(escapeXml(bookTitle)).append("</path>\n")
      val monthlyGrouped = stats.groupBy { it.yearMonth.statisticMonth() ?: it.yearMonth }
      for ((yearMonth, monthStats) in monthlyGrouped.toSortedMap()) {
        val totalSec = monthStats.sumOf { it.durationSeconds }
        if (totalSec > 0) {
          sb.append("        <time>").append(escapeXml(yearMonth)).append(" ").append(totalSec).append("</time>\n")
        }
      }
      sb.append("    </book>\n")
    }
    sb.append("</root>")
    return sb.toString()
  }

  private fun escapeXml(text: String): String {
    return text.replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;")
      .replace("\"", "&quot;")
      .replace("'", "&apos;")
  }
}
