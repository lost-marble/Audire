package io.github.falseavarice.audire.features.folderPicker.selectType

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import io.github.falseavarice.audire.core.ui.GlassCard
import io.github.falseavarice.audire.core.ui.GlassFeatureIcon
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.navigation.Origin
import io.github.falseavarice.audire.core.strings.R as StringsR
import io.github.falseavarice.audire.core.ui.R as UiR

@Composable
internal fun FolderModeBook(
  book: SelectFolderTypeViewState.Book,
  origin: Origin,
  modifier: Modifier = Modifier,
) {
  GlassCard(modifier) {
    Column {
      val coverModifier = Modifier
        .aspectRatio(16F / 9F)
        .padding(start = 8.dp, end = 8.dp, top = 8.dp)
      if (origin == Origin.Onboarding) {
        GlassFeatureIcon(AudireIcons.Book, coverModifier)
      } else {
        Image(
          modifier = coverModifier.clip(MaterialTheme.shapes.medium),
          contentScale = ContentScale.Crop,
          painter = painterResource(id = UiR.drawable.album_art),
          contentDescription = null,
        )
      }
      Text(
        modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp),
        text = book.name,
        maxLines = 3,
        style = MaterialTheme.typography.bodyMedium,
      )
      Text(
        modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
        text = pluralStringResource(
          id = StringsR.plurals.folder_type_file_count,
          count = book.fileCount,
          book.fileCount,
        ),
        style = MaterialTheme.typography.bodySmall,
      )
    }
  }
}
