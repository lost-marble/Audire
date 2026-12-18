package io.github.falseavarice.listenn.features.folderPicker.addcontent

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.logging.api.Logger
import io.github.falseavarice.listenn.core.strings.R
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons
import io.github.falseavarice.listenn.features.folderPicker.folderPicker.FileTypeSelection

@Composable
internal fun SelectFolderButtonRow(
  onAdd: (FileTypeSelection, Uri) -> Unit,
  onPickerUnavailable: () -> Unit,
) {
  Row(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.Center,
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
      icon = ListennIcons.Folder,
      text = stringResource(id = R.string.folder_add_type_folder),
      onClick = {
        try {
          documentTreeLauncher.launch(null)
        } catch (e: ActivityNotFoundException) {
          Logger.w(e, "Could not add folder")
          onPickerUnavailable()
        }
      },
    )
    Spacer(modifier = Modifier.size(8.dp))
    SelectFolderButton(
      icon = ListennIcons.AudioFile,
      text = stringResource(id = R.string.folder_add_type_file),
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
