package io.github.falseavarice.listenn.features.folderPicker.folderPicker

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.core.data.folders.AudiobookFolders
import io.github.falseavarice.listenn.core.data.folders.FolderType
import io.github.falseavarice.listenn.core.documentfile.nameWithoutExtension
import io.github.falseavarice.listenn.core.featureflag.FeatureFlag
import io.github.falseavarice.listenn.core.featureflag.KioskModeFeatureFlagQualifier
import io.github.falseavarice.listenn.core.scanner.MediaScanTrigger
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.Navigator
import io.github.falseavarice.listenn.navigation.Origin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import io.github.falseavarice.listenn.core.strings.R as StringsR

@Inject
class FolderPickerViewModel(
  private val audiobookFolders: AudiobookFolders,
  private val mediaScanner: MediaScanTrigger,
  private val navigator: Navigator,
  @KioskModeFeatureFlagQualifier
  private val kioskModeFeatureFlag: FeatureFlag<Boolean>,
) {
  private val scope = MainScope()
  private var reconnecting by mutableStateOf(false)
  private var reconnectError by mutableStateOf<Int?>(null)

  @Composable
  fun viewState(): FolderPickerViewState {
    val kioskMode = remember { kioskModeFeatureFlag.get() }
    if (kioskMode) {
      return FolderPickerViewState(
        items = kioskModeItems,
        showActions = false,
      )
    }

    val folders: List<FolderPickerViewState.Item> by remember {
      items()
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    return FolderPickerViewState(folders, reconnecting = reconnecting, reconnectError = reconnectError)
  }

  private fun items(): Flow<List<FolderPickerViewState.Item>> {
    return audiobookFolders.sources().map { sources ->
      withContext(Dispatchers.IO) {
        sources.map { (uri, type, documentFile) ->
          val name = documentFile?.nameWithoutExtension()
            ?: uri.lastPathSegment?.substringAfter(':')?.substringAfterLast('/')
            ?: ""
          FolderPickerViewState.Item(name, uri, type, available = documentFile != null)
        }.sortedDescending()
      }
    }
  }

  internal fun onCloseClick() {
    navigator.goBack()
  }

  internal fun add() {
    navigator.goTo(
      Destination.AddContent(
        Origin.Default,
      ),
    )
  }

  fun removeFolder(item: FolderPickerViewState.Item) {
    scope.launch {
      audiobookFolders.remove(item.id, item.folderType)
      mediaScanner.scan(restartIfScanning = true)
    }
  }

  internal fun reconnect(
    original: Uri,
    type: FolderType,
    selected: Uri,
  ) {
    if (reconnecting) return
    if (original != selected) {
      reconnectError = StringsR.string.library_folders_reconnect_original
      return
    }
    reconnecting = true
    reconnectError = null
    scope.launch {
      try {
        reconnectError = when (mediaScanner.importSource(selected, type)) {
          MediaScanTrigger.ImportResult.Imported -> {
            mediaScanner.scan(restartIfScanning = true)
            null
          }
          MediaScanTrigger.ImportResult.NoPlayableAudio -> StringsR.string.folder_import_no_playable_audio
          MediaScanTrigger.ImportResult.AccessDenied -> StringsR.string.folder_import_access_denied
          MediaScanTrigger.ImportResult.Failed -> StringsR.string.folder_import_failed
        }
      } finally {
        reconnecting = false
      }
    }
  }

  internal fun pickerUnavailable() {
    reconnectError = StringsR.string.folder_import_picker_unavailable
  }

  internal fun dismissReconnectError() {
    reconnectError = null
  }

  private companion object {
    val kioskModeItems = listOf(
      FolderPickerViewState.Item(
        name = "Audiobooks",
        id = Uri.EMPTY,
        folderType = FolderType.Root,
      ),
      FolderPickerViewState.Item(
        name = "Sci-Fi",
        id = Uri.EMPTY,
        folderType = FolderType.SingleFolder,
      ),
      FolderPickerViewState.Item(
        name = "Non-Fiction",
        id = Uri.EMPTY,
        folderType = FolderType.SingleFolder,
      ),
    )
  }
}
