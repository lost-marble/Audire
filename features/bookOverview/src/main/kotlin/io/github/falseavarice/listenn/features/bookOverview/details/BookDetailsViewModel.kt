package io.github.falseavarice.listenn.features.bookOverview.details

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesTo
import io.github.falseavarice.listenn.core.common.DispatcherProvider
import io.github.falseavarice.listenn.core.common.MainScope
import io.github.falseavarice.listenn.core.data.BookContent
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.repo.BookRepository
import io.github.falseavarice.listenn.core.logging.api.Logger
import io.github.falseavarice.listenn.core.playback.PlayerController
import io.github.falseavarice.listenn.core.scanner.EmbeddedBookSynopsis
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.Navigator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

@AssistedInject
class BookDetailsViewModel(
  private val bookRepository: BookRepository,
  private val catalog: OpenLibraryCatalog,
  private val embeddedBookSynopsis: EmbeddedBookSynopsis,
  private val playerController: PlayerController,
  private val navigator: Navigator,
  dispatcherProvider: DispatcherProvider,
  @Assisted private val bookId: BookId,
) {

  private val scope = MainScope(dispatcherProvider)
  private val mutableState = MutableStateFlow<BookDetailsViewState>(BookDetailsViewState.Loading)
  val state: StateFlow<BookDetailsViewState> = mutableState.asStateFlow()
  private var loadJob: Job? = null

  init {
    load()
  }

  fun onRetry() {
    load(forceRefresh = true)
  }

  fun onBackClick() {
    navigator.goBack()
  }

  fun onPlayClick() {
    if (state.value !is BookDetailsViewState.Content) return
    playerController.play(bookId)
    navigator.goTo(Destination.Playback(bookId))
  }

  fun onSourceClick(workKey: String) {
    navigator.goTo(Destination.Website("https://openlibrary.org$workKey"))
  }

  fun close() {
    scope.cancel()
  }

  private fun load(forceRefresh: Boolean = false) {
    loadJob?.cancel()
    loadJob = scope.launch {
      val savedBook = bookRepository.get(bookId)?.content
      if (savedBook == null) {
        mutableState.value = BookDetailsViewState.NotFound
        return@launch
      }

      val content = if (savedBook.synopsis == null) {
        savedBook.copy(synopsis = embeddedBookSynopsis.read(savedBook.chapters.first()))
      } else {
        savedBook
      }
      mutableState.value = BookDetailsViewState.Content(
        book = content,
        isLoading = false,
        hasError = false,
      )
      if (!forceRefresh && content.hasFreshCatalogDetails()) {
        return@launch
      }

      mutableState.value = BookDetailsViewState.Content(
        book = content,
        isLoading = true,
        hasError = false,
      )
      try {
        val details = catalog.lookup(content.name, content.author)
        var savedContent: BookContent? = null
        bookRepository.updateBook(bookId) { current ->
          current.copy(
            synopsis = details.synopsis ?: current.synopsis ?: content.synopsis,
            nextSeriesTitle = details.nextSeriesTitle,
            openLibraryWorkKey = details.workKey,
            openLibrarySeriesKey = details.seriesKey,
            onlineDetailsFetchedAt = System.currentTimeMillis(),
          ).also { savedContent = it }
        }
        mutableState.value = savedContent?.let {
          BookDetailsViewState.Content(it, isLoading = false, hasError = false)
        } ?: BookDetailsViewState.NotFound
      } catch (exception: IOException) {
        showLookupError(content, exception)
      } catch (exception: HttpException) {
        showLookupError(content, exception)
      } catch (exception: SerializationException) {
        showLookupError(content, exception)
      } catch (exception: CancellationException) {
        throw exception
      }
    }
  }

  private fun showLookupError(
    content: BookContent,
    exception: Exception,
  ) {
    Logger.w(exception, "Failed to look up Open Library details for ${content.name}")
    mutableState.value = BookDetailsViewState.Content(
      book = content,
      isLoading = false,
      hasError = true,
    )
  }

  private fun BookContent.hasFreshCatalogDetails(): Boolean {
    val fetchedAt = onlineDetailsFetchedAt ?: return false
    return System.currentTimeMillis() - fetchedAt < CATALOG_CACHE_DURATION_MILLIS
  }

  @AssistedFactory
  interface Factory {
    fun create(bookId: BookId): BookDetailsViewModel

    @ContributesTo(AppScope::class)
    interface Provider {
      val bookDetailsViewModelFactory: Factory
    }
  }

  sealed interface BookDetailsViewState {
    data object Loading : BookDetailsViewState
    data object NotFound : BookDetailsViewState
    data class Content(
      val book: BookContent,
      val isLoading: Boolean,
      val hasError: Boolean,
    ) : BookDetailsViewState
  }

  private companion object {
    const val CATALOG_CACHE_DURATION_MILLIS = 30L * 24 * 60 * 60 * 1_000
  }
}
