package io.github.falseavarice.listenn.core.data.repo

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.data.BookContent
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.repo.internals.dao.BookActivity
import io.github.falseavarice.listenn.core.data.repo.internals.dao.BookContentDao
import io.github.falseavarice.listenn.core.data.repo.internals.dao.BookProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
public class BookContentRepoImpl(private val dao: BookContentDao) : BookContentRepo {

  private val writer = Mutex()

  // Books are deactivated in place, so their indices remain stable across scans.
  private val indices = ConcurrentHashMap<BookId, Int>()
  private val dispatcher = Dispatchers.IO.limitedParallelism(1)
  private val cache = MutableStateFlow<List<BookContent>?>(null)

  private suspend fun fillCache() {
    if (cache.value != null) return
    withContext(dispatcher) {
      writer.withLock {
        if (cache.value == null) {
          val rows = dao.all()
          rows.forEachIndexed { index, book -> indices[book.id] = index }
          cache.value = rows
        }
      }
    }
  }

  override fun flow(): Flow<List<BookContent>> {
    return cache.onStart { fillCache() }.filterNotNull()
  }

  override suspend fun all(): List<BookContent> {
    fillCache()
    return cache.value!!
  }

  override fun flow(id: BookId): Flow<BookContent?> {
    return cache.onStart { fillCache() }
      .filterNotNull()
      .map { contents -> indices[id]?.let { contents.getOrNull(it) } }
      .distinctUntilChanged()
  }

  override suspend fun get(id: BookId): BookContent? {
    fillCache()
    return indices[id]?.let { cache.value!!.getOrNull(it) }
  }

  override suspend fun setAllInactiveExcept(ids: List<BookId>) {
    val active = ids.toHashSet()
    write { contents ->
      val changes = mutableListOf<BookActivity>()
      val updated = contents.map { content ->
        val isActive = content.id in active
        if (content.isActive == isActive) return@map content
        changes += BookActivity(content.id, isActive)
        content.copy(isActive = isActive)
      }
      if (changes.isEmpty()) return@write contents
      dao.updateActivity(changes)
      updated
    }
  }

  override suspend fun update(
    id: BookId,
    transform: (BookContent?) -> BookContent?,
  ) {
    write { contents ->
      val index = indices[id] ?: -1
      val previous = contents.getOrNull(index)
      val next = transform(previous) ?: return@write contents
      require(next.id == id)
      if (next == previous) return@write contents
      if (previous == null) {
        dao.insert(next)
        indices[id] = contents.size
        return@write contents + next
      }
      if (previous.chapters == next.chapters && previous.withProgressOf(next) == next) {
        dao.updateProgress(
          BookProgress(id, next.currentChapter, next.positionInChapter, next.lastPlayedAt, next.missingChapter, next.missingPositionMs),
        )
      } else {
        dao.update(next)
      }
      contents.toMutableList().also { it[index] = next }
    }
  }

  private fun BookContent.withProgressOf(next: BookContent): BookContent = copy(
    currentChapter = next.currentChapter,
    positionInChapter = next.positionInChapter,
    lastPlayedAt = next.lastPlayedAt,
    missingChapter = next.missingChapter,
    missingPositionMs = next.missingPositionMs,
  )

  private suspend fun write(block: suspend (List<BookContent>) -> List<BookContent>) {
    fillCache()
    withContext(dispatcher) {
      writer.withLock {
        // A cancelled scan must never leave a committed row unpublished.
        withContext(NonCancellable) {
          cache.value = block(checkNotNull(cache.value))
        }
      }
    }
  }
}
