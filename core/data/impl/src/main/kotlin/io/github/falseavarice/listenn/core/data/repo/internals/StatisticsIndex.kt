package io.github.falseavarice.listenn.core.data.repo.internals

import io.github.falseavarice.listenn.core.data.BookContent
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.ListeningStatistic
import java.io.File
import java.net.URLDecoder
import java.time.YearMonth

private val spaces = Regex("\\s+")
private val monthPattern = Regex("""(\d{4})-(\d{1,2})""")

internal fun String.statisticTitle(): String = trim().replace(spaces, " ").lowercase()

internal fun String.statisticMonth(): String? {
  val parts = monthPattern.matchEntire(trim()) ?: return null
  val month = parts.groupValues[2].toInt()
  if (month !in 1..12) return null
  return YearMonth.of(parts.groupValues[1].toInt(), month).toString()
}

// Play position updates must not invalidate the statistics view.
internal data class StatisticBook(val id: BookId, val title: String, val cover: File?, val author: String?) {
  constructor(book: BookContent) : this(book.id, book.name, book.cover, book.author)
}

/** Resolve aliases without rewriting historical rows or using a title as proof of identity. */
internal class StatisticsIndex(
  books: List<StatisticBook>,
  history: List<ListeningStatistic>,
  imports: List<ParsedSmartAudioBook> = emptyList(),
) {
  private val byKey = books.associateBy { it.id.statisticsKey() }.toMutableMap()
  private val titleOnly = history.filter { it.bookId == null }.mapTo(mutableSetOf()) { it.bookTitle.statisticTitle() }
  private val candidates = mutableMapOf<String, MutableSet<BookId>>()

  init {
    // A distinct path may have been imported before Android granted access to its folder.
    val unmatched = history.mapNotNullTo(mutableSetOf()) { it.bookId?.value }
      .filterTo(mutableSetOf()) { it.startsWith("listenn-stat:") && it !in byKey }
    for (entry in imports) {
      val path = entry.normalizedPath()
      if ('/' in path && entry.statistics.first().bookId == null) unmatched.add(path.pathKey().value)
    }
    if (unmatched.isNotEmpty()) {
      val aliases = mutableMapOf<String, MutableSet<StatisticBook>>()
      for (book in books) {
        var path = book.id.decodedPath().substringAfterLast("/document/").substringAfter(':').trim('/')
        while ('/' in path) {
          val key = path.pathKey().value
          if (key in unmatched) aliases.getOrPut(key) { mutableSetOf() }.add(book)
          path = path.substringAfter('/')
        }
      }
      for ((key, matches) in aliases) matches.singleOrNull()?.let { byKey[key] = it }
    }
    for (book in books) add(book.title, book.id)
    for (row in history) {
      val id = row.bookId ?: continue
      add(row.bookTitle, byKey[id.statisticsKey()]?.id ?: id)
    }
  }

  private fun add(title: String, id: BookId) {
    candidates.getOrPut(title.statisticTitle()) { mutableSetOf() }.add(id)
  }

  fun book(id: BookId?): StatisticBook? = id?.let { byKey[it.statisticsKey()] }

  fun resolve(row: ListeningStatistic): ListeningStatistic {
    val id = row.bookId ?: candidates[row.bookTitle.statisticTitle()]?.singleOrNull()
    val match = book(id)
    return row.copy(
      bookId = match?.id ?: id,
      bookTitle = match?.title ?: row.bookTitle,
      yearMonth = row.yearMonth.statisticMonth() ?: row.yearMonth,
    )
  }

  fun resolveImports(parsed: List<ParsedSmartAudioBook>): List<ParsedSmartAudioBook> {
    val paths = parsed.filter { it.statistics.first().bookId == null }
      .groupBy({ it.bookTitle.statisticTitle() }, { it.normalizedPath() })
      .mapValues { it.value.toSet() }

    return parsed.map { entry ->
      val first = entry.statistics.first()
      val title = first.bookTitle.statisticTitle()
      val ids = candidates[title].orEmpty()
      val path = entry.normalizedPath()
      val pathId = path.pathKey()
      val id = when {
        first.bookId != null -> first.bookId
        book(pathId) != null || pathId in ids -> pathId
        '/' in path -> {
          // Parent folders distinguish editions even across separate imports.
          val suffix = "/" + path.split('/').takeLast(2).joinToString("/")
          val match = ids.singleOrNull { it.decodedPath().replace(':', '/').endsWith(suffix) }
          when {
            match != null -> match
            paths[title].orEmpty().size > 1 || ids.size > 1 -> pathId
            ids.isEmpty() && title in titleOnly -> null
            // A different parent is evidence of a separate edition, even if only one is scanned.
            else -> pathId
          }
        }
        else -> ids.singleOrNull()
      }
      entry.copy(statistics = entry.statistics.map { resolve(it.copy(bookId = id)) })
    }
  }

  private fun String.pathKey(): BookId = BookId(BookId("import-path:$this").statisticsKey())

  private fun ParsedSmartAudioBook.normalizedPath(): String =
    rawPath.trim().replace('\\', '/').trim('/')

  private fun BookId.decodedPath(): String = try {
    URLDecoder.decode(value.replace("+", "%2B"), "UTF-8").replace('\\', '/').trimEnd('/')
  } catch (_: IllegalArgumentException) {
    value
  }
}
