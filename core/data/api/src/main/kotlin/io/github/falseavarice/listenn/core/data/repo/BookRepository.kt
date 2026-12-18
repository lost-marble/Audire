package io.github.falseavarice.listenn.core.data.repo

import io.github.falseavarice.listenn.core.data.Book
import io.github.falseavarice.listenn.core.data.BookContent
import io.github.falseavarice.listenn.core.data.BookId
import kotlinx.coroutines.flow.Flow

public interface BookRepository {

  public fun flow(): Flow<List<Book>>

  public suspend fun all(): List<Book>

  public fun flow(id: BookId): Flow<Book?>

  public suspend fun get(id: BookId): Book?

  public suspend fun updateBook(
    id: BookId,
    update: (BookContent) -> BookContent,
  )

  public fun getCached(id: BookId): Book? = null
}
