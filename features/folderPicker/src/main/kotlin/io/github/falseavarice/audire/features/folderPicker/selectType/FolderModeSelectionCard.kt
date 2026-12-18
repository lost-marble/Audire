package io.github.falseavarice.audire.features.folderPicker.selectType

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.falseavarice.audire.core.ui.AudireTheme
import io.github.falseavarice.audire.core.ui.GlassCard
import io.github.falseavarice.audire.core.strings.R as StringsR

@Composable
internal fun FolderModeSelectionCard(
  onFolderModeSelect: (FolderMode) -> Unit,
  selectedFolderMode: FolderMode?,
) {
  GlassCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.selectableGroup()) {
      FolderMode.entries.forEach { folderMode ->
        val selected = selectedFolderMode == folderMode
        val tint = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f) else Color.Transparent
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(tint)
            .selectable(
              selected = selected,
              role = Role.RadioButton,
              onClick = { onFolderModeSelect(folderMode) },
            )
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = stringResource(folderMode.title()), style = MaterialTheme.typography.titleMedium)
            Text(
              text = stringResource(folderMode.description()),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          RadioButton(selected = selected, onClick = null)
        }
      }
    }
  }
}

@StringRes
private fun FolderMode.description(): Int = when (this) {
  FolderMode.Audiobooks -> StringsR.string.folder_mode_root_description
  FolderMode.SingleBook -> StringsR.string.folder_mode_single_description
  FolderMode.Authors -> StringsR.string.folder_mode_author_description
}

@StringRes
private fun FolderMode.title(): Int {
  return when (this) {
    FolderMode.Audiobooks -> StringsR.string.folder_mode_root_title
    FolderMode.SingleBook -> StringsR.string.folder_mode_single_title
    FolderMode.Authors -> StringsR.string.folder_mode_author_title
  }
}

@Composable
@Preview
private fun FolderModeSelectionCardPreview() {
  AudireTheme {
    FolderModeSelectionCard(
      onFolderModeSelect = {},
      selectedFolderMode = FolderMode.Audiobooks,
    )
  }
}
