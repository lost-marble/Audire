package io.github.falseavarice.listenn.features.cover

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavEntry
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import io.github.falseavarice.listenn.core.common.rootGraphAs
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.ui.ListennTheme
import io.github.falseavarice.listenn.features.cover.api.SearchResponse
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.NavEntryProvider
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

@ContributesTo(AppScope::class)
interface SelectCoverFromInternetProvider {

  @Provides
  @IntoSet
  fun selectCoverFromInternetNavEntryProvider(): NavEntryProvider<*> = NavEntryProvider<Destination.CoverFromInternet> { key ->
    NavEntry(key) {
      SelectCoverFromInternet(
        bookId = key.bookId,
      )
    }
  }
}

@Composable
fun SelectCoverFromInternet(bookId: BookId) {
  val viewModel = retain(bookId.value) {
    rootGraphAs<SelectCoverFromInternetViewModel.Factory.Provider>()
      .factory
      .create(bookId)
  }

  val sink = MutableSharedFlow<SelectCoverFromInternetViewModel.Events>(extraBufferCapacity = 1)
  SelectCoverFromInternet(
    viewState = viewModel.viewState(sink),
    onCloseClick = viewModel::onCloseClick,
    onCoverClick = {
      sink.tryEmit(SelectCoverFromInternetViewModel.Events.CoverClick(it))
    },
    onRetry = {
      sink.tryEmit(SelectCoverFromInternetViewModel.Events.Retry)
    },
    onQueryChange = {
      sink.tryEmit(SelectCoverFromInternetViewModel.Events.QueryChange(it))
    },
  )
}

@Composable
private fun SelectCoverFromInternet(
  viewState: SelectCoverFromInternetViewModel.ViewState,
  onCloseClick: () -> Unit,
  onCoverClick: (SearchResponse.ImageResult) -> Unit,
  onRetry: () -> Unit,
  onQueryChange: (String) -> Unit,
) {
  Box(Modifier.fillMaxSize()) {
    CoverContents(
      viewState = viewState,
      onCoverClick = onCoverClick,
      onRetry = onRetry,
    )
    CoverSearchBar(
      onCloseClick = onCloseClick,
      onQueryChange = onQueryChange,
      viewState = viewState,
    )
  }
}

@Preview
@Composable
private fun ErrorPreview() {
  ListennTheme {
    Surface {
      SelectCoverFromInternet(
        viewState = SelectCoverFromInternetViewModel.ViewState.Error("Searching..."),
        onCloseClick = {},
        onCoverClick = {},
        onRetry = {},
        onQueryChange = {},
      )
    }
  }
}

@Preview
@Composable
private fun ListPreview() {
  ListennTheme {
    Surface {
      val element = SearchResponse.ImageResult(
        width = 100,
        height = 100,
        image = "image",
        thumbnail = "thumb",
      )
      val items = MutableStateFlow(
        PagingData.from(
          buildList<SearchResponse.ImageResult> {
            repeat(10) {
              add(element)
            }
          },
        ),
      ).collectAsLazyPagingItems()
      SelectCoverFromInternet(
        viewState = SelectCoverFromInternetViewModel.ViewState.Content(
          items = items,
          query = "Search Term",
        ),
        onCloseClick = {},
        onCoverClick = {},
        onRetry = {},
        onQueryChange = {},
      )
    }
  }
}
