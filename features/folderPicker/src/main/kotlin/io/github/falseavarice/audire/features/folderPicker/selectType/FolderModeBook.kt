package io.github.falseavarice.audire.features.folderPicker.selectType

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.falseavarice.audire.core.ui.GlassFeatureIcon
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.core.strings.R as StringsR

@Composable
internal fun FolderModeBook(
  book: SelectFolderTypeViewState.Book,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    GlassFeatureIcon(AudireIcons.Book, Modifier.size(48.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = book.name,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.titleSmall,
      )
      Text(
        text = pluralStringResource(StringsR.plurals.folder_type_file_count, book.fileCount, book.fileCount),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
