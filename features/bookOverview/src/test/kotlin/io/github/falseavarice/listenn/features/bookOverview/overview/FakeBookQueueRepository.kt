package io.github.falseavarice.listenn.features.bookOverview.overview

import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.repo.BookQueueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeBookQueueRepository(initial: List<BookId> = emptyList()) : BookQueueRepository {

  private val _queueFlow = MutableStateFlow(initial)
  override val queueFlow: StateFlow<List<BookId>> = _queueFlow.asStateFlow()

  override suspend fun addToQueue(bookIds: List<BookId>) {
    _queueFlow.update { current ->
      val currentSet = current.toSet()
      current + bookIds.filter { it !in currentSet }
    }
  }

  override suspend fun removeFromQueue(bookIds: Set<BookId>) {
    _queueFlow.update { current ->
      current.filter { it !in bookIds }
    }
  }

  override suspend fun peekNext(): BookId? = queueFlow.value.firstOrNull()

  override suspend fun reorder(bookIds: List<BookId>) {
    _queueFlow.value = bookIds
  }

  override suspend fun clearQueue() {
    _queueFlow.value = emptyList()
  }
}
