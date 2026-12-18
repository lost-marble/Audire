package io.github.falseavarice.listenn.core.data.repo

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.data.Chapter
import io.github.falseavarice.listenn.core.data.ChapterId
import io.github.falseavarice.listenn.core.data.repo.internals.dao.ChapterDao
import io.github.falseavarice.listenn.core.data.runForMaxSqlVariableNumber
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
public class ChapterRepoImpl(private val dao: ChapterDao) : ChapterRepo {

  internal val revision = MutableStateFlow(0L)
  private val replacements = ConcurrentHashMap<ChapterId, Long>()
  private val mutex = Mutex()
  private val cache = mutableMapOf<ChapterId, Chapter?>()

  internal fun changedSince(
    ids: List<ChapterId>,
    version: Long,
  ): Boolean = ids.any { (replacements[it] ?: 0L) > version }

  override suspend fun get(id: ChapterId): Chapter? = mutex.withLock {
    // this does not use getOrPut because a `null` value should also be cached
    if (!cache.containsKey(id)) {
      cache[id] = dao.chapter(id)
    }
    cache[id]
  }

  internal suspend fun warmup(ids: List<ChapterId>): Unit = mutex.withLock {
    val missing = ids.filter { it !in cache }
    missing
      .runForMaxSqlVariableNumber {
        dao.chapters(it)
      }
      .forEach { cache[it.id] = it }
  }

  override suspend fun put(chapter: Chapter): Unit = mutex.withLock {
    val previous = if (cache.containsKey(chapter.id)) cache[chapter.id] else dao.chapter(chapter.id)
    if (previous == chapter) return@withLock
    withContext(NonCancellable) {
      dao.insert(chapter)
      cache[chapter.id] = chapter
      // A replacement can change durations or marks without changing the list of chapter IDs.
      if (previous != null) {
        val next = revision.value + 1
        replacements[chapter.id] = next
        revision.value = next
      }
    }
  }
}
