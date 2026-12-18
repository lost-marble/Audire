package io.github.falseavarice.audire.features.folderPicker.addcontent

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.falseavarice.audire.core.logging.api.Logger
import io.github.falseavarice.audire.core.strings.R
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.features.folderPicker.folderPicker.FileTypeSelection

@Composable
internal fun SourceChoices(
  onAdd: (FileTypeSelection, Uri) -> Unit,
  onPickerUnavailable: () -> Unit,
) {
  Column(
    Modifier.fillMaxWidth().padding(top = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    val openDocumentLauncher = rememberLauncherForActivityResult(
      ActivityResultContracts.OpenDocument(),
    ) { uri ->
      if (uri != null) {
        onAdd(FileTypeSelection.File, uri)
      }
    }
    val documentTreeLauncher =
      rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
          onAdd(FileTypeSelection.Folder, uri)
        }
      }

    SelectFolderButton(
      icon = AudireIcons.Folder,
      text = stringResource(id = R.string.folder_add_type_folder),
      description = stringResource(R.string.folder_add_folder_hint),
      onClick = {
        try {
          documentTreeLauncher.launch(null)
        } catch (e: ActivityNotFoundException) {
          Logger.w(e, "Could not add folder")
          onPickerUnavailable()
        }
      },
    )
    SelectFolderButton(
      icon = AudireIcons.AudioFile,
      text = stringResource(id = R.string.folder_add_type_file),
      description = stringResource(R.string.folder_add_file_hint),
      onClick = {
        try {
          openDocumentLauncher.launch(arrayOf("audio/*", "application/octet-stream", "video/mp4", "video/webm", "video/x-matroska"))
        } catch (e: ActivityNotFoundException) {
          Logger.w(e, "Could not add file")
          onPickerUnavailable()
        }
      },
    )
  }
}
