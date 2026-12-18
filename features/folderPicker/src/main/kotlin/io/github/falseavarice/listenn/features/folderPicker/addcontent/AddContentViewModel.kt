package io.github.falseavarice.listenn.features.folderPicker.addcontent

import android.net.Uri
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import io.github.falseavarice.listenn.core.data.folders.FolderType
import io.github.falseavarice.listenn.features.folderPicker.folderPicker.FileTypeSelection
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.Navigator
import io.github.falseavarice.listenn.navigation.Origin

@AssistedInject
class AddContentViewModel(
  private val navigator: Navigator,
  @Assisted
  private val origin: Origin,
) {

  internal fun add(
    uri: Uri,
    type: FileTypeSelection,
  ) {
    when (type) {
      FileTypeSelection.File -> {
        navigator.goTo(Destination.ImportAudiobooks(uri, FolderType.SingleFile, origin))
      }
      FileTypeSelection.Folder -> {
        navigator.goTo(
          Destination.SelectFolderType(
            uri = uri,
            origin = origin,
          ),
        )
      }
    }
  }

  internal fun back() {
    navigator.goBack()
  }

  @AssistedFactory
  interface Factory {
    fun create(origin: Origin): AddContentViewModel
  }
}
