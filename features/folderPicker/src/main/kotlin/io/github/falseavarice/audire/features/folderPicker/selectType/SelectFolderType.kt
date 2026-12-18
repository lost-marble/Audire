package io.github.falseavarice.audire.features.folderPicker.selectType

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import androidx.navigation3.runtime.NavEntry
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import io.github.falseavarice.audire.core.common.rootGraphAs
import io.github.falseavarice.audire.core.ui.GlassActionButton
import io.github.falseavarice.audire.core.ui.SetupNavigation
import io.github.falseavarice.audire.core.ui.SetupStep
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
  Column(
    modifier = Modifier.fillMaxSize().safeDrawingPadding(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    SetupNavigation(
      onBack = onBackClick,
      step = if (origin == Origin.Onboarding) SetupStep.Library else null,
      modifier = Modifier.widthIn(max = 640.dp),
    )
    LazyColumn(
      modifier = Modifier.weight(1f).widthIn(max = 640.dp).fillMaxWidth(),
      contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text(
          text = stringResource(StringsR.string.folder_type_title),
          style = MaterialTheme.typography.headlineMedium,
          modifier = Modifier.padding(bottom = 4.dp).semantics { heading() },
        )
      }
      item {
        FolderModeSelectionCard(
          onFolderModeSelect = onFolderModeSelect,
          selectedFolderMode = viewState.selectedFolderMode,
        )
      }
      when {
        viewState.loading -> item {
          Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.size(32.dp))
          }
        }
        viewState.noBooksDetected -> item {
          Column(Modifier.padding(vertical = 12.dp)) {
            Text(stringResource(StringsR.string.folder_type_book_example_empty))
            TextButton(onClick = onBackClick) {
              Text(stringResource(StringsR.string.folder_import_choose_folder))
            }
          }
        }
        else -> {
          item {
            Text(
              text = stringResource(StringsR.string.folder_type_book_example_header),
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.padding(top = 12.dp).semantics { heading() },
            )
          }
          items(viewState.books) { book -> FolderModeBook(book) }
        }
      }
    }
    if (viewState.addButtonVisible) {
      val count = viewState.books.size
      GlassActionButton(
        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        onClick = onAddClick,
      ) {
        Text(pluralStringResource(StringsR.plurals.folder_type_add_books, count, count))
      }
    }
  }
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
