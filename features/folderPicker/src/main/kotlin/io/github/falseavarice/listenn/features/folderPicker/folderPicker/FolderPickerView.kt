package io.github.falseavarice.listenn.features.folderPicker.folderPicker

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import io.github.falseavarice.listenn.core.common.rootGraphAs
import io.github.falseavarice.listenn.core.data.folders.FolderType
import io.github.falseavarice.listenn.core.ui.GlassActionButton
import io.github.falseavarice.listenn.core.ui.GlassListItem
import io.github.falseavarice.listenn.core.ui.GlassScaffold
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons
import io.github.falseavarice.listenn.features.folderPicker.FolderTypeIcon
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.NavEntryProvider
import io.github.falseavarice.listenn.core.strings.R as StringsR

@ContributesTo(AppScope::class)
interface FolderPickerGraph {
  val folderPickerViewModel: FolderPickerViewModel
}

@ContributesTo(AppScope::class)
interface FolderPickerProvider {

  @Provides
  @IntoSet
  fun folderPickerNavEntryProvider(): NavEntryProvider<*> = NavEntryProvider<Destination.FolderPicker> { key ->
    NavEntry(key) {
      FolderOverview()
    }
  }
}

@Composable
fun FolderOverview() {
  val viewModel: FolderPickerViewModel = retain<FolderPickerViewModel> {
    rootGraphAs<FolderPickerGraph>()
      .folderPickerViewModel
  }
  val viewState = viewModel.viewState()
  val snackbar = remember { SnackbarHostState() }
  val error = viewState.reconnectError?.let { stringResource(it) }
  LaunchedEffect(error) {
    if (error != null) {
      snackbar.showSnackbar(error)
      viewModel.dismissReconnectError()
    }
  }
  var originalUri by rememberSaveable { mutableStateOf<Uri?>(null) }
  var originalType by rememberSaveable { mutableStateOf<FolderType?>(null) }
  val onReconnectResult: (Uri?) -> Unit = { uri ->
    val original = originalUri
    val type = originalType
    originalUri = null
    originalType = null
    if (original != null && type != null && uri != null) {
      viewModel.reconnect(original, type, uri)
    }
  }
  val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), onReconnectResult)
  val openFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree(), onReconnectResult)
  FolderOverviewView(
    viewState = viewState,
    snackbar = snackbar,
    onAddClick = {
      viewModel.add()
    },
    onDeleteClick = {
      viewModel.removeFolder(it)
    },
    onReconnectClick = { item ->
      originalUri = item.id
      originalType = item.folderType
      try {
        if (item.folderType == FolderType.SingleFile) {
          openFile.launch(arrayOf("audio/*", "application/octet-stream", "video/mp4", "video/webm", "video/x-matroska"))
        } else {
          openFolder.launch(item.id)
        }
      } catch (_: ActivityNotFoundException) {
        originalUri = null
        originalType = null
        viewModel.pickerUnavailable()
      }
    },
    onCloseClick = viewModel::onCloseClick,
  )
}

@Composable
private fun FolderOverviewView(
  viewState: FolderPickerViewState,
  onAddClick: () -> Unit,
  onDeleteClick: (FolderPickerViewState.Item) -> Unit,
  onReconnectClick: (FolderPickerViewState.Item) -> Unit,
  onCloseClick: () -> Unit,
  snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
  val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
  GlassScaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    snackbarHost = { SnackbarHost(snackbar) },
    topBar = {
      MediumTopAppBar(
        scrollBehavior = scrollBehavior,
        title = {
          Text(text = stringResource(StringsR.string.library_folders_title))
        },
        navigationIcon = {
          IconButton(onClick = onCloseClick) {
            Icon(
              imageVector = ListennIcons.ArrowBack,
              contentDescription = stringResource(StringsR.string.common_action_close),
            )
          }
        },
      )
    },
    floatingActionButton = {
      if (viewState.showActions) {
        val text = stringResource(id = StringsR.string.common_action_add)
        GlassActionButton(
          text = {
            Text(text)
          },
          onClick = {
            onAddClick()
          },
          icon = {
            Icon(
              imageVector = ListennIcons.Add,
              contentDescription = text,
            )
          },
        )
      }
    },
  ) { contentPadding ->
    LazyColumn(contentPadding = contentPadding) {
      item { Spacer(modifier = Modifier.size(16.dp)) }
      items(viewState.items) { item ->
        GlassListItem(
          leadingContent = {
            FolderTypeIcon(folderType = item.folderType)
          },
          supportingContent = if (item.available) {
            null
          } else {
            {
              Column {
                Text(stringResource(StringsR.string.library_folders_unavailable))
                if (viewState.showActions) {
                  TextButton(onClick = { onReconnectClick(item) }, enabled = !viewState.reconnecting) {
                    Text(stringResource(StringsR.string.library_folders_reconnect))
                  }
                }
              }
            }
          },
          trailingContent = if (viewState.showActions) {
            {
              IconButton(onClick = { onDeleteClick(item) }, enabled = !viewState.reconnecting) {
                Icon(ListennIcons.Delete, stringResource(StringsR.string.common_action_delete))
              }
            }
          } else {
            null
          },
        ) {
          Text(text = item.name)
        }
      }
      if (viewState.showActions) {
        item { Spacer(modifier = Modifier.size(88.dp)) }
      }
    }
  }
}

@Suppress("ktlint:compose:preview-public-check")
@Composable
@Preview
fun FolderOverviewPreview() {
  FolderOverviewView(
    viewState = FolderPickerViewState(
      items = listOf(
        FolderPickerViewState.Item(
          name = "My Audiobooks",
          id = Uri.EMPTY,
          folderType = FolderType.Root,
        ),
        FolderPickerViewState.Item(
          name = "Bobiverse 1-4",
          id = Uri.EMPTY,
          folderType = FolderType.SingleFolder,
        ),
        FolderPickerViewState.Item(
          name = "Harry Potter 1",
          id = Uri.EMPTY,
          folderType = FolderType.SingleFile,
        ),
      ),
    ),
    onAddClick = { },
    onDeleteClick = {},
    onReconnectClick = {},
    onCloseClick = {},
  )
}
