package io.github.falseavarice.listenn.core.data.repo

import io.github.falseavarice.listenn.core.data.BookContent
import io.github.falseavarice.listenn.core.data.BookId
import kotlinx.coroutines.flow.Flow

public interface BookContentRepo {
  public fun flow(): Flow<List<BookContent>>

  public suspend fun all(): List<BookContent>
  public fun flow(id: BookId): Flow<BookContent?>

  public suspend fun get(id: BookId): BookContent?

  public suspend fun setAllInactiveExcept(ids: List<BookId>)

  /** Transform the latest stored row atomically. Returning null leaves it unchanged. */
  public suspend fun update(
    id: BookId,
    transform: (BookContent?) -> BookContent?,
  )

  public suspend fun put(content: BookContent) {
    update(content.id) { content }
  }
}
