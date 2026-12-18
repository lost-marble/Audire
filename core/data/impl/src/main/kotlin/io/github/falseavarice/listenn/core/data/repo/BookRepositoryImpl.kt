package io.github.falseavarice.listenn.core.data.repo

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.data.Book
import io.github.falseavarice.listenn.core.data.BookContent
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.logging.api.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
public class BookRepositoryImpl(
  private val chapterRepo: ChapterRepoImpl,
  private val contentRepo: BookContentRepo,
) : BookRepository {

  private data class CachedBook(val book: Book, val revision: Long)

  private val cachedBooks = ConcurrentHashMap<BookId, CachedBook>()

  @Volatile
  private var warmedUp = false
  private val mutex = Mutex()

  private suspend fun warmUp() {
    if (warmedUp) return
    mutex.withLock {
      if (warmedUp) return@withLock
      val chapters = contentRepo.all()
        .filter { it.isActive }
        .flatMap { it.chapters }
      chapterRepo.warmup(chapters)
      warmedUp = true
    }
  }

  override fun flow(): Flow<List<Book>> {
    return combine(contentRepo.flow(), chapterRepo.revision) { contents, _ ->
      contents.mapNotNull { if (it.isActive) it.book() else null }
    }.distinctUntilChanged().conflate().flowOn(Dispatchers.Default)
  }

  override suspend fun all(): List<Book> {
    return withContext(Dispatchers.Default) {
      contentRepo.all().mapNotNull { if (it.isActive) it.book() else null }
    }
  }

  override fun flow(id: BookId): Flow<Book?> {
    return combine(contentRepo.flow(id), chapterRepo.revision) { content, _ ->
      content?.book()
    }.distinctUntilChanged().flowOn(Dispatchers.Default)
  }

  override fun getCached(id: BookId): Book? = cachedBooks[id]?.book

  override suspend fun get(id: BookId): Book? {
    val content = contentRepo.get(id) ?: return null
    val cached = cachedBooks[id]
    if (cached != null && cached.book.content === content && cached.revision == chapterRepo.revision.value) return cached.book
    return withContext(Dispatchers.Default) { content.book() }
  }

  override suspend fun updateBook(
    id: BookId,
    update: (BookContent) -> BookContent,
  ) {
    val cached = cachedBooks[id]
    contentRepo.update(id) { current ->
      if (current == null) return@update null
      val updated = update(current)
      if (updated.currentChapter != current.currentChapter || updated.positionInChapter != current.positionInChapter) {
        updated.copy(missingChapter = null, missingPositionMs = null)
      } else {
        updated
      }
    }
    if (cached != null && contentRepo.get(id) !== cached.book.content) cachedBooks.remove(id, cached)
  }

  private suspend fun BookContent.book(): Book? {
    val revision = chapterRepo.revision.value
    val cached = cachedBooks[id]
    if (cached != null && cached.book.content === this) {
      if (cached.revision == revision) return cached.book
      if (!chapterRepo.changedSince(chapters, cached.revision)) {
        cachedBooks.replace(id, cached, CachedBook(cached.book, revision))
        return cached.book
      }
    }
    warmUp()
    val book = Book(
      content = this,
      chapters = chapters.map { chapterId ->
        val chapter = chapterRepo.get(chapterId)
        if (chapter == null) {
          Logger.w("Missing chapter with id=$chapterId for $this")
          return null
        }
        chapter
      },
    )
    cachedBooks[book.id] = CachedBook(book, revision)
    return book
  }
}
