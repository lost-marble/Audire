package io.github.falseavarice.audire.features.folderPicker.selectType

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import androidx.navigation3.runtime.NavEntry
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import io.github.falseavarice.audire.core.common.rootGraphAs
import io.github.falseavarice.audire.core.ui.GlassScaffold
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.navigation.Destination
import io.github.falseavarice.audire.navigation.NavEntryProvider
import io.github.falseavarice.audire.navigation.Origin
import io.github.falseavarice.audire.core.strings.R as StringsR

@ContributesTo(AppScope::class)
interface SelectFolderTypeGraph {
  val selectFolderTypeViewModelFactory: SelectFolderTypeViewModel.Factory
}

@ContributesTo(AppScope::class)
interface SelectFolderTypeProvider {

  @Provides
  @IntoSet
  fun selectFolderTypeNavEntryProvider(): NavEntryProvider<*> = NavEntryProvider<Destination.SelectFolderType> { key ->
    NavEntry(key) {
      SelectFolderType(
        uri = key.uri,
        origin = key.origin,
      )
    }
  }
}

@Composable
fun SelectFolderType(
  uri: Uri,
  origin: Origin,
) {
  val context = LocalContext.current
  val viewModel = retain(uri.toString(), origin.name) {
    rootGraphAs<SelectFolderTypeGraph>().selectFolderTypeViewModelFactory
      .create(
        uri = uri,
        origin = origin,
        documentFile = DocumentFile.fromTreeUri(context, uri)!!,
      )
  }
  SelectFolderType(
    viewState = viewModel.viewState(),
    origin = origin,
    onFolderModeSelect = viewModel::setFolderMode,
    onAddClick = viewModel::add,
    onBackClick = viewModel::onCloseClick,
  )
}

@Composable
private fun SelectFolderType(
  origin: Origin,
  viewState: SelectFolderTypeViewState,
  onFolderModeSelect: (FolderMode) -> Unit,
  onAddClick: () -> Unit,
  onBackClick: () -> Unit,
) {
  val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
  GlassScaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    floatingActionButton = {
      AddingFab(addButtonVisible = viewState.addButtonVisible, onAddClick = onAddClick)
    },
    topBar = {
      AppBar(scrollBehavior, onBackClick)
    },
  ) { contentPadding ->
    Content(
      origin = origin,
      contentPadding = contentPadding,
      onFolderModeSelect = onFolderModeSelect,
      onBackClick = onBackClick,
      viewState = viewState,
    )
  }
}

@Composable
private fun Content(
  origin: Origin,
  contentPadding: PaddingValues,
  viewState: SelectFolderTypeViewState,
  onFolderModeSelect: (FolderMode) -> Unit,
  onBackClick: () -> Unit,
) {
  LazyVerticalGrid(
    columns = GridCells.Adaptive(150.dp),
    contentPadding = contentPadding,
    modifier = Modifier.fillMaxSize(),
  ) {
    item(
      key = "header",
      span = { GridItemSpan(maxLineSpan) },
    ) {
      FolderModeSelectionCard(
        onFolderModeSelect = onFolderModeSelect,
        selectedFolderMode = viewState.selectedFolderMode,
      )
    }
    item(
      key = "folderStructureExplanation",
      span = { GridItemSpan(maxLineSpan) },
    ) {
      Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
          modifier = Modifier.padding(top = 24.dp),
          text = stringResource(id = StringsR.string.folder_type_book_example_header),
          style = MaterialTheme.typography.headlineSmall,
        )
      }
    }
    if (viewState.loading) {
      item(
        key = "loading",
        span = { GridItemSpan(maxLineSpan) },
      ) {
        Box(Modifier.padding(top = 24.dp)) {
          CircularProgressIndicator(
            Modifier
              .size(48.dp)
              .align(Alignment.Center),
          )
        }
      }
    } else {
      if (viewState.noBooksDetected) {
        item(
          key = "noBooksDetected",
          span = { GridItemSpan(maxLineSpan) },
        ) {
          Column(Modifier.padding(16.dp)) {
            Text(text = stringResource(id = StringsR.string.folder_type_book_example_empty))
            TextButton(onClick = onBackClick) {
              Text(stringResource(StringsR.string.folder_import_choose_folder))
            }
          }
        }
      } else {
        item(span = { GridItemSpan(maxLineSpan) }) {
          Spacer(modifier = Modifier.size(16.dp))
        }
        items(viewState.books) { book ->
          FolderModeBook(
            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp, end = 8.dp, start = 8.dp),
            book = book,
            origin = origin,
          )
        }
        item { Spacer(modifier = Modifier.size(24.dp)) }
      }
    }
  }
}

@Composable
private fun AppBar(
  scrollBehavior: TopAppBarScrollBehavior,
  onBackClick: () -> Unit,
) {
  MediumTopAppBar(
    scrollBehavior = scrollBehavior,
    navigationIcon = {
      IconButton(onClick = onBackClick) {
        Icon(
          imageVector = AudireIcons.Close,
          contentDescription = stringResource(id = StringsR.string.common_action_close),
        )
      }
    },
    title = {
      Text(text = stringResource(id = StringsR.string.folder_type_title))
    },
  )
}

@Preview
@Composable
private fun SelectFolderTypePreview() {
  SelectFolderType(
    origin = Origin.Onboarding,
    onBackClick = {},
    onFolderModeSelect = {},
    viewState = SelectFolderTypeViewState(
      books = listOf(
        SelectFolderTypeViewState.Book("Cats", 42),
        SelectFolderTypeViewState.Book("Dogs", 12),
      ),
      selectedFolderMode = FolderMode.SingleBook,
      noBooksDetected = false,
      loading = false,
      addButtonVisible = true,
    ),
    onAddClick = {},
  )
}
