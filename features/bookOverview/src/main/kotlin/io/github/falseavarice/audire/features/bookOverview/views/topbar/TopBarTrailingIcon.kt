package io.github.falseavarice.audire.features.bookOverview.views.topbar

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import io.github.falseavarice.audire.core.strings.R
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.features.bookOverview.views.GridColumnsIcon
import io.github.falseavarice.audire.features.bookOverview.views.SettingsIcon

@Composable
internal fun TopBarTrailingIcon(
  onAddAudiobook: (() -> Unit)?,
  showFolderPickerIcon: Boolean,
  showGridColumnsIcon: Boolean,
  gridColumnCount: Int,
  onGridColumnCountChange: (Int) -> Unit,
  onBookFolderClick: () -> Unit,
  onSettingsClick: () -> Unit,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    if (showGridColumnsIcon) {
      GridColumnsIcon(
        gridColumnCount = gridColumnCount,
        onGridColumnCountChange = onGridColumnCountChange,
      )
    }
    if (showFolderPickerIcon) {
      IconButton(onClick = onBookFolderClick) {
        Icon(AudireIcons.Folder, contentDescription = stringResource(R.string.library_folders_title))
      }
    } else if (onAddAudiobook != null) {
      IconButton(onClick = onAddAudiobook) {
        Icon(AudireIcons.Add, contentDescription = stringResource(R.string.library_empty_add_audiobook))
      }
    }
    SettingsIcon(onSettingsClick)
  }
}
