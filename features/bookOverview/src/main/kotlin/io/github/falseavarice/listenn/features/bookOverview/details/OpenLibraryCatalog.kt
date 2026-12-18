package io.github.falseavarice.listenn.features.bookOverview.details

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

@SingleIn(AppScope::class)
@Inject
class OpenLibraryCatalog(private val api: OpenLibraryApi) {

  private val requestMutex = Mutex()
  private var lastRequestAt: Long? = null

  internal suspend fun lookup(
    title: String,
    author: String?,
  ): CatalogDetails {
    val catalogTitle = title.replaceFirst(Regex("^\\d+\\.\\s+"), "")
    val search = request { api.search(catalogTitle, author) }
    val matchingWorks = search.docs.filter { it.title.normalized() == catalogTitle.normalized() }
    val selectedWork = matchingWorks.firstOrNull { work ->
      author.isNullOrBlank() ||
        work.authors.isEmpty() ||
        work.authors.any { it.normalized() == author.normalized() }
    } ?: return CatalogDetails()

    val workId = selectedWork.key.substringAfterLast('/')
    val work = request { api.work(workId) }
    val seriesKey = work.series.firstOrNull()?.series?.key
    val nextTitle = seriesKey?.let { key ->
      val seriesId = key.substringAfterLast('/')
      val entries = request { api.seriesSeeds(seriesId) }.entries
      val currentWorkId = selectedWork.key.substringAfterLast('/')
      val currentIndex = entries.indexOfFirst { it.url.substringAfterLast('/') == currentWorkId }
      if (currentIndex >= 0) entries.getOrNull(currentIndex + 1)?.title else null
    }

    return CatalogDetails(
      synopsis = work.description.toSynopsis(),
      nextSeriesTitle = nextTitle,
      workKey = selectedWork.key,
      seriesKey = seriesKey,
    )
  }

  private suspend fun <T> request(block: suspend () -> T): T = requestMutex.withLock {
    val now = System.currentTimeMillis()
    val waitMillis = lastRequestAt?.let { 1_000L - (now - it) } ?: 0L
    if (waitMillis > 0) {
      delay(waitMillis)
    }
    lastRequestAt = System.currentTimeMillis()
    block()
  }

  private fun String.normalized(): String = filter(Char::isLetterOrDigit).lowercase()

  private fun kotlinx.serialization.json.JsonElement?.toSynopsis(): String? {
    val value = when (this) {
      is JsonPrimitive -> contentOrNull
      is JsonObject -> get("value")?.jsonPrimitive?.contentOrNull
      else -> null
    }
    return value?.trim()?.takeIf(String::isNotEmpty)
  }
}

internal data class CatalogDetails(
  val synopsis: String? = null,
  val nextSeriesTitle: String? = null,
  val workKey: String? = null,
  val seriesKey: String? = null,
)
