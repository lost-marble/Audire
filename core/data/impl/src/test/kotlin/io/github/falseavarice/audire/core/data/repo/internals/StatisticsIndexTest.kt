package io.github.falseavarice.audire.core.data.repo.internals

import io.github.falseavarice.audire.core.data.BookId
import io.github.falseavarice.audire.core.data.ListeningStatistic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StatisticsIndexTest {
  private val first = StatisticBook(BookId("content://books/document/primary%3ABooks%2FA%2FEcho"), "Echo", null, "A")
  private val second = StatisticBook(BookId("content://books/document/primary%3ABooks%2FB%2FEcho"), "Echo", null, "B")

  private fun row(id: BookId?, title: String, month: String = "2025-01") =
    ListeningStatistic(bookId = id, bookTitle = title, yearMonth = month, durationSeconds = 60)

  @Test
  fun `legacy titles and opaque backups follow a uniquely identified renamed book`() {
    val rows = listOf(
      row(null, "  old   NAME ", "2025-1"),
      row(BookId(first.id.statisticsKey()), "Old name"),
      row(first.id, "Echo"),
    )
    val index = StatisticsIndex(listOf(first), rows)
    val resolved = rows.map(index::resolve)
    assertEquals(setOf(first.id), resolved.map { it.bookId }.toSet())
    assertEquals(setOf("Echo"), resolved.map { it.bookTitle }.toSet())
    val xml = SmartAudioBookPlayerXmlSerializer.serialize(resolved)
    assertFalse(xml.contains("content://"))
    assertTrue(xml.contains("""audireKey="audire-stat:"""))
    val exported = SmartAudioBookPlayerXmlParser.parse(xml).single()
    assertEquals(BookId(first.id.statisticsKey()), exported.bookId)
    assertEquals("2025-01", exported.yearMonth)
    assertEquals(180L, exported.durationSeconds)
  }

  @Test
  fun `ambiguous title history stays separate from both known editions`() {
    val rows = listOf(row(first.id, "Echo"), row(second.id, "Echo"), row(null, "Echo"))
    val index = StatisticsIndex(listOf(first, second), rows)
    val resolved = rows.map(index::resolve)
    assertNull(resolved.last().bookId)
    assertEquals(3, resolved.groupBy { it.groupKey() }.size)
  }

  @Test
  fun `distinct paths survive imports before the first scan and resolve afterwards`() {
    val parsed = SmartAudioBookPlayerXmlParser.parseDetailed(
      """<root>
        <book><path>Books\A\Echo</path><time>2025-1 60</time></book>
        <book><path>Books/B/Echo</path><time>2025-01 90</time></book>
      </root>""",
    )
    val initial = StatisticsIndex(emptyList(), emptyList())
    val imported = initial.resolveImports(parsed).flatMap { it.statistics }
    assertNotEquals(imported.first().groupKey(), imported.last().groupKey())
    val scanned = StatisticsIndex(listOf(first, second), imported)
    val resolved = imported.map(scanned::resolve)
    assertEquals(listOf(first.id, second.id), resolved.map { it.bookId })
    assertEquals(resolved, scanned.resolveImports(parsed).flatMap { it.statistics })
    assertEquals(listOf("2025-01", "2025-01"), resolved.map { it.yearMonth })
  }

  @Test
  fun `different imports do not reuse the only previously imported path with a matching title`() {
    fun entry(path: String) = ParsedSmartAudioBook(path, "Echo", listOf(row(null, "Echo")))
    val a = StatisticsIndex(emptyList(), emptyList()).resolveImports(listOf(entry("A/Echo"))).single()
    val b = StatisticsIndex(emptyList(), a.statistics).resolveImports(listOf(entry("B/Echo"))).single()
    assertNotEquals(a.statistics.single().groupKey(), b.statistics.single().groupKey())
    assertNull("2025-13".statisticMonth())
  }
}
