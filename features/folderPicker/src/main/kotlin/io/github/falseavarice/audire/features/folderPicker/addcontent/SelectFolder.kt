package io.github.falseavarice.audire.features.folderPicker.addcontent

import android.net.Uri
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.falseavarice.audire.core.ui.SetupHeading
import io.github.falseavarice.audire.core.ui.SetupPage
import io.github.falseavarice.audire.core.ui.SetupStep
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.features.folderPicker.folderPicker.FileTypeSelection
import io.github.falseavarice.audire.navigation.Origin
import io.github.falseavarice.audire.core.strings.R as StringsR

@Composable
internal fun SelectFolder(
  onBack: () -> Unit,
  onAdd: (FileTypeSelection, Uri) -> Unit,
  origin: Origin,
  modifier: Modifier = Modifier,
) {
  var pickerUnavailable by remember { mutableStateOf(false) }
  SetupPage(
    modifier = modifier,
    step = if (origin == Origin.Onboarding) SetupStep.Library else null,
    onBack = onBack,
  ) {
    SetupHeading(
      icon = AudireIcons.LibraryBooks,
      title = stringResource(
        when (origin) {
          Origin.Default -> StringsR.string.folder_add_title_default
          Origin.Onboarding -> StringsR.string.folder_add_title_onboarding
        },
      ),
      description = stringResource(StringsR.string.folder_add_type_subtitle),
    )
    SourceChoices(
      onAdd = onAdd,
      onPickerUnavailable = { pickerUnavailable = true },
    )
    if (pickerUnavailable) {
      Text(
        text = stringResource(StringsR.string.folder_import_picker_unavailable),
        color = MaterialTheme.colorScheme.error,
      )
    }
  }
}

@Composable
@Preview
private fun SelectFolderPreview() {
  SelectFolder(
    onBack = {},
    onAdd = { _, _ -> },
    origin = Origin.Default,
  )
}
