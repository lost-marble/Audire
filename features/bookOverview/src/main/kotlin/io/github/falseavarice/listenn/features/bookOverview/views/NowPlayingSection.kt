package io.github.falseavarice.listenn.features.bookOverview.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import io.github.falseavarice.listenn.core.ui.PlayButton
import io.github.falseavarice.listenn.core.ui.coverGlassSurface
import io.github.falseavarice.listenn.features.bookOverview.overview.BookOverviewItemViewState
import io.github.falseavarice.listenn.core.strings.R as StringsR
import io.github.falseavarice.listenn.core.ui.R as UiR

@Composable
internal fun NowPlayingSection(
  book: BookOverviewItemViewState,
  onClick: () -> Unit,
  isPlaying: Boolean,
  onPlayPause: () -> Unit,
  modifier: Modifier = Modifier,
  actions: (@Composable () -> Unit)? = null,
) {
  val progress = book.progress.takeUnless { it.isNaN() }?.coerceIn(0f, 1f) ?: 0f
  val shape = MaterialTheme.shapes.large

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(StringsR.string.queue_now_playing),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(start = 4.dp),
      )
      if (actions != null) {
        actions()
      }
    }

    Surface(
      onClick = onClick,
      shape = shape,
      color = Color.Transparent,
      contentColor = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier
        .fillMaxWidth()
        .coverGlassSurface(cover = book.cover, shape = shape, elevation = 5.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(72.dp)
              .clip(MaterialTheme.shapes.small),
            contentAlignment = Alignment.Center,
          ) {
            AsyncImage(
              model = book.cover,
              contentDescription = null,
              modifier = Modifier.matchParentSize(),
              contentScale = ContentScale.Crop,
              fallback = painterResource(id = UiR.drawable.album_art),
              error = painterResource(id = UiR.drawable.album_art),
            )
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = book.name,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            val subtitle = listOfNotNull(
              book.author?.takeIf { it.isNotBlank() },
              book.remainingTime.takeIf { it.isNotEmpty() },
            ).joinToString(" • ")
            if (subtitle.isNotEmpty()) {
              Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          PlayButton(playing = isPlaying, fabSize = 48.dp, iconSize = 24.dp, onPlayClick = onPlayPause)
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          BookProgressIndicator(
            progress = progress,
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
            modifier = Modifier.weight(1f).height(6.dp),
            showTrackWhenEmpty = true,
          )
          Text(
            text = "${(progress * 100).toInt()}%",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
