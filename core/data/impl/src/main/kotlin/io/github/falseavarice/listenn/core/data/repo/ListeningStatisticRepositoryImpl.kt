package io.github.falseavarice.listenn.core.data.repo

import android.content.Context
import androidx.documentfile.provider.DocumentFile
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.BookStatistic
import io.github.falseavarice.listenn.core.data.ImportResult
import io.github.falseavarice.listenn.core.data.ListeningStatistic
import io.github.falseavarice.listenn.core.data.MonthlyStatistic
import io.github.falseavarice.listenn.core.data.StatisticsSummary
import io.github.falseavarice.listenn.core.data.folders.AudiobookFolders
import io.github.falseavarice.listenn.core.data.folders.FolderType
import io.github.falseavarice.listenn.core.data.repo.internals.SmartAudioBookPlayerXmlParser
import io.github.falseavarice.listenn.core.data.repo.internals.SmartAudioBookPlayerXmlSerializer
import io.github.falseavarice.listenn.core.data.repo.internals.StatisticBook
import io.github.falseavarice.listenn.core.data.repo.internals.StatisticsIndex
import io.github.falseavarice.listenn.core.data.repo.internals.dao.ListeningStatisticDao
import io.github.falseavarice.listenn.core.data.repo.internals.groupKey
import io.github.falseavarice.listenn.core.data.repo.internals.latestStatistic
import io.github.falseavarice.listenn.core.data.repo.internals.statisticMonth
import io.github.falseavarice.listenn.core.data.repo.internals.statisticTitle
import io.github.falseavarice.listenn.core.data.repo.internals.statisticsKey
import io.github.falseavarice.listenn.core.logging.api.Logger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.URI
import java.time.LocalDate
import java.time.YearMonth

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
public class ListeningStatisticRepositoryImpl(
  private val dao: ListeningStatisticDao,
  private val contentRepo: BookContentRepo,
  private val audiobookFolders: AudiobookFolders,
  private val context: Context,
) : ListeningStatisticRepository {

  private val statisticsDirectory = if (context.packageName.endsWith(".preview")) {
    "!Listenn Preview Audiobook Player Statistics"
  } else {
    "!Listenn Audiobook Player Statistics"
  }

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val events = Channel<suspend () -> Unit>(Channel.UNLIMITED)
  private val pendingExport by lazy { File(context.filesDir, "statistics-export-pending") }
  private var dirty = false
  private var visible = false
  private var hadPlayback = false
  private val session = ListeningSession { id, date, seconds ->
    contentRepo.get(id)?.let { record(id, it.name, seconds, date, it.cover) }
  }

  init {
    scope.launch {
      for (event in events) {
        try {
          event()
        } catch (e: Exception) {
          Logger.w(e, "Could not process listening statistics")
        }
      }
    }
  }

  // Serialize imports, playback changes and exports without blocking UI or playback callbacks.
  private fun enqueue(event: suspend () -> Unit) {
    events.trySend(event).getOrThrow()
  }

  private suspend fun <T> submit(operation: suspend () -> T): T {
    val result = CompletableDeferred<T>()
    enqueue {
      try {
        check(result.complete(operation()))
      } catch (e: Exception) {
        check(result.completeExceptionally(e))
      }
    }
    return result.await()
  }

  override fun onPlaybackChanged(
    bookId: BookId?,
    stopped: Boolean,
  ) {
    val now = ListeningClock()
    enqueue {
      if (bookId != null) hadPlayback = true
      session.change(bookId, now)
      if (stopped && hadPlayback) {
        hadPlayback = false
        if (!visible) syncIfPending()
      }
    }
  }

  override fun onAppVisibilityChanged(visible: Boolean) {
    val now = ListeningClock()
    enqueue {
      this.visible = visible
      if (!visible) {
        session.checkpoint(now)
        syncIfPending()
      }
    }
  }

  private fun monthlyTotals(rows: List<ListeningStatistic>): List<MonthlyStatistic> {
    return rows.groupBy { it.yearMonth.statisticMonth() ?: it.yearMonth }.map { (month, stats) ->
      MonthlyStatistic(month, stats.sumOf { it.durationSeconds })
    }.sortedByDescending { it.yearMonth }
  }

  private val library = contentRepo.flow()
    .map { books -> books.map(::StatisticBook) }
    .distinctUntilChanged()

  private fun bookTotals(rows: List<ListeningStatistic>, library: List<StatisticBook>): List<BookStatistic> {
    val index = StatisticsIndex(library, rows)
    val groups = rows.map(index::resolve).groupBy { it.groupKey() }.values
    val counts = groups.groupingBy { it.latestStatistic().bookTitle.statisticTitle() }.eachCount()
    return groups.map { group ->
      val latest = group.latestStatistic()
      val book = index.book(latest.bookId)
      val sharedTitle = counts.getValue(latest.bookTitle.statisticTitle()) > 1
      BookStatistic(
        bookTitle = latest.bookTitle,
        bookId = latest.bookId,
        totalSeconds = group.sumOf { it.durationSeconds },
        coverUrl = book?.cover?.toURI()?.toString() ?: latest.coverUrl ?: group.firstNotNullOfOrNull { it.coverUrl },
        author = book?.author?.takeIf { sharedTitle },
      )
    }.sortedByDescending { it.totalSeconds }
  }

  private val summaryStateFlow = combine(dao.observeAll(), library) { rows, booksInLibrary ->
    val months = monthlyTotals(rows)
    val books = bookTotals(rows, booksInLibrary)
    val current = YearMonth.now().toString()
    StatisticsSummary(
      totalSeconds = months.sumOf { it.totalSeconds },
      thisMonthSeconds = months.find { it.yearMonth == current }?.totalSeconds ?: 0L,
      booksCount = books.size,
      monthlyStats = months,
      bookStats = books,
    )
  }.stateIn(scope, SharingStarted.WhileSubscribed(), null)

  override fun getMonthlyStatistics(): Flow<List<MonthlyStatistic>> {
    return dao.observeAll().map { monthlyTotals(it) }.flowOn(Dispatchers.Default)
  }

  override fun getBookStatistics(): Flow<List<BookStatistic>> {
    return combine(dao.observeAll(), library) { rows, books -> bookTotals(rows, books) }.flowOn(Dispatchers.IO)
  }

  override fun getTotalListeningTimeSeconds(): Flow<Long> {
    return dao.observeAll().map { rows -> rows.sumOf { it.durationSeconds } }.flowOn(Dispatchers.Default)
  }

  override fun getStatisticsSummary(): StateFlow<StatisticsSummary?> {
    val now = ListeningClock()
    enqueue { session.checkpoint(now) }
    return summaryStateFlow
  }

  override suspend fun recordListeningTime(
    bookId: BookId?,
    bookTitle: String,
    seconds: Long,
  ) {
    if (seconds <= 0L || bookTitle.isBlank()) return
    val date = LocalDate.now()
    submit { record(bookId, bookTitle, seconds, date, bookId?.let { contentRepo.get(it)?.cover }) }
  }

  private suspend fun monthRows(
    id: BookId?,
    title: String,
    month: String,
  ): List<ListeningStatistic> {
    // An XML import can precede the first library scan. Include its opaque ID when the real URI becomes known.
    return dao.findByBookAndMonth(id, id?.let { BookId(it.statisticsKey()) }, title, month)
  }

  private suspend fun record(
    id: BookId?,
    title: String,
    seconds: Long,
    date: LocalDate,
    cover: File?,
  ) {
    val month = YearMonth.from(date).toString()
    val existing = monthRows(id, title, month).firstOrNull()
    val coverUrl = existing?.coverUrl ?: getOrPersistCover(id, title, cover)
    val row = existing ?: ListeningStatistic(
      bookId = id,
      bookTitle = title,
      yearMonth = month,
      day = date.toString(),
      durationSeconds = 0,
    )
    val updated = row.copy(bookId = id, bookTitle = title, durationSeconds = row.durationSeconds + seconds, coverUrl = coverUrl)
    saveIfChanged(existing, updated)
  }

  private suspend fun saveIfChanged(
    existing: ListeningStatistic?,
    next: ListeningStatistic,
  ) {
    if (existing == next) return
    if (existing == null) dao.insert(next) else dao.update(next)
    if (!dirty) {
      dirty = true
      try {
        pendingExport.createNewFile()
      } catch (e: IOException) {
        Logger.w(e, "Could not persist the pending statistics export")
      }
    }
  }

  override suspend fun importSmartAudioBookPlayerXml(
    xmlContent: String,
    coverProvider: (suspend (rawPath: String, bookTitle: String) -> InputStream?)?,
  ): ImportResult = submit {
    val parsed = SmartAudioBookPlayerXmlParser.parseDetailed(xmlContent)
    require(parsed.isNotEmpty()) { "No valid listening statistics" }
    val stored = dao.getAll()
    val index = StatisticsIndex(contentRepo.all().map(::StatisticBook), stored, parsed)
    val existingMonths = stored.map(index::resolve).groupBy { it.groupKey() to it.yearMonth }
    val incoming = index.resolveImports(parsed).groupBy { it.statistics.first().groupKey() }
    val titleCounts = incoming.values.groupingBy { it.first().bookTitle.statisticTitle() }.eachCount()
    val imported = mutableSetOf<String>()
    var added = 0L
    for ((groupKey, entries) in incoming) {
      val book = entries.first()
      val first = book.statistics.first()
      val id = first.bookId
      val title = first.bookTitle
      val match = index.book(id)
      val cover = getOrPersistCover(id, title, match?.cover) ?: try {
        val keyed = id?.statisticsKey()?.substringAfter(':')
        val uniqueTitle = titleCounts[book.bookTitle.statisticTitle()] == 1
        val stream = keyed?.let { coverProvider?.invoke(it, it) }
          ?: if (uniqueTitle) coverProvider?.invoke(book.rawPath, book.bookTitle) else null
        stream?.let { persistCoverStream(id, title, it) }
      } catch (e: Exception) {
        Logger.w(e, "Error importing statistic cover")
        null
      }
      for ((month, stats) in entries.flatMap { it.statistics }.groupBy { it.yearMonth }) {
        val rows = existingMonths[groupKey to month].orEmpty()
        val existing = rows.lastOrNull()
        val delta = (stats.sumOf { it.durationSeconds } - rows.sumOf { it.durationSeconds }).coerceAtLeast(0L)
        val row = existing ?: stats.first().copy(bookId = id, bookTitle = title, durationSeconds = 0)
        val next = row.copy(bookId = id, durationSeconds = row.durationSeconds + delta, coverUrl = row.coverUrl ?: cover)
        if (existing != next) {
          saveIfChanged(existing, next)
          imported.add(next.groupKey())
          added += delta
        }
      }
    }
    ImportResult(imported.size, added)
  }

  private fun coverFile(
    id: BookId?,
    title: String,
  ): File {
    val name = id?.statisticsKey()?.substringAfter(':') ?: title.hashCode().toString().replace('-', 'n')
    return File(context.filesDir, "statisticCovers/stat_cover_$name.png")
  }

  private fun persistCoverStream(
    id: BookId?,
    title: String,
    stream: InputStream,
  ): String? = stream.use { input ->
    val file = coverFile(id, title)
    file.parentFile?.mkdirs()
    try {
      val bytes = file.outputStream().use { input.copyTo(it) }
      if (bytes > 0) file.toURI().toString() else null
    } catch (e: IOException) {
      file.delete()
      Logger.w(e, "Could not copy statistics cover")
      null
    }
  }

  private fun getOrPersistCover(
    id: BookId?,
    title: String,
    source: File?,
  ): String? {
    val existing = coverFile(id, title)
    if (existing.length() > 0L) return existing.toURI().toString()
    if (source == null || source.length() == 0L) return null
    return try {
      persistCoverStream(id, title, source.inputStream())
    } catch (e: IOException) {
      Logger.w(e, "Could not read statistics cover")
      null
    }
  }

  override suspend fun clearStatistics() {
    val now = ListeningClock()
    submit {
      dao.clearAll()
      session.reset(now)
      dirty = false
      pendingExport.delete()
      try {
        File(context.filesDir, "statisticCovers").deleteRecursively()
        primaryFolder()?.findFile(statisticsDirectory)?.findFile("statistics.xml")?.delete()
      } catch (e: Exception) {
        Logger.w(e, "Error clearing synced statistics")
      }
    }
  }

  private suspend fun primaryFolder(): DocumentFile? {
    val folders = audiobookFolders.all().first()
    val primary = folders[FolderType.Root]?.firstOrNull()
      ?: folders[FolderType.SingleFolder]?.firstOrNull()
      ?: folders[FolderType.Author]?.firstOrNull()
      ?: return null
    return DocumentFile.fromTreeUri(context, primary.uri)
  }

  private suspend fun syncIfPending() {
    if (!dirty && !pendingExport.exists()) return
    val root = primaryFolder()?.takeIf { it.isDirectory && it.canWrite() } ?: return
    val directory = root.findFile(statisticsDirectory) ?: root.createDirectory(statisticsDirectory) ?: return
    val stored = dao.getAll()
    val index = StatisticsIndex(contentRepo.all().map(::StatisticBook), stored)
    val rows = stored.map(index::resolve)
    if (rows.isEmpty()) {
      dirty = false
      pendingExport.delete()
      return
    }
    val files = directory.listFiles().associateBy { it.name }
    val xml = files["statistics.xml"] ?: directory.createFile("text/xml", "statistics.xml") ?: return
    val data = SmartAudioBookPlayerXmlSerializer.serialize(rows).toByteArray(Charsets.UTF_8)
    val resolver = context.contentResolver
    val output = resolver.openOutputStream(xml.uri, "wt") ?: return
    output.use { it.write(data) }

    for (group in rows.groupBy { it.groupKey() }.values) {
      val latest = group.latestStatistic()
      val local = coverFile(latest.bookId, latest.bookTitle)
      val source = if (local.length() > 0L) {
        local
      } else {
        // Older versions stored covers by title. Keep those files usable after upgrading.
        val url = group.firstNotNullOfOrNull { it.coverUrl } ?: continue
        val uri = runCatching { URI(url) }.getOrNull() ?: continue
        if (uri.scheme != "file") continue
        val file = File(uri)
        if (file.length() == 0L) continue
        file
      }
      val base = latest.bookId?.statisticsKey()?.substringAfter(':') ?: sanitizeFileName(latest.bookTitle)
      val name = "$base.jpg"
      val dest = files[name] ?: directory.createFile("image/jpeg", name) ?: return
      if (dest.length() == source.length()) continue
      val stream = resolver.openOutputStream(dest.uri, "wt") ?: return
      stream.use { out -> source.inputStream().use { it.copyTo(out) } }
    }
    dirty = false
    pendingExport.delete()
  }

  private fun sanitizeFileName(name: String): String {
    val reservedChars = setOf('/', '\\', '?', '%', '*', ':', '|', '"', '<', '>', '.')
    val sb = StringBuilder(name.length)
    for (c in name) {
      if (c in reservedChars) {
        sb.append('_')
      } else {
        sb.append(c)
      }
    }
    return sb.toString().trim()
  }
}
