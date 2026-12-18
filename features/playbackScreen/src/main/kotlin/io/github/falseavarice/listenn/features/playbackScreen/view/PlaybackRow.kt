package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.strings.R
import io.github.falseavarice.listenn.core.ui.PlayButton
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons

@Composable
internal fun PlaybackRow(
  playing: Boolean,
  isLocked: Boolean,
  isCustomBackground: Boolean,
  showChapterNavigation: Boolean,
  rewindTimeInSeconds: Int,
  fastForwardTimeInSeconds: Int,
  onPlayClick: () -> Unit,
  onRewindClick: () -> Unit,
  onFastForwardClick: () -> Unit,
  onSkipToNext: () -> Unit,
  onSkipToPrevious: () -> Unit,
) {
  val iconColor = if (isCustomBackground) Color.White else MaterialTheme.colorScheme.onSurface
  val isDarkSurface = MaterialTheme.colorScheme.onSurface.luminance() > MaterialTheme.colorScheme.surface.luminance()
  val playButtonContainerColor = if (isCustomBackground || isDarkSurface) Color.White else Color(0xFF1C1B1F)
  val playButtonContentColor = if (isCustomBackground || isDarkSurface) Color(0xFF1C1B1F) else Color.White

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceEvenly,
  ) {
    if (showChapterNavigation) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        PlaybackIconButton(
          imageVector = ListennIcons.SkipPrevious,
          contentDescription = stringResource(id = R.string.playback_chapter_previous),
          enabled = !isLocked,
          tint = iconColor,
          onClick = onSkipToPrevious,
          size = 40.dp,
        )
        Spacer(modifier = Modifier.height(14.dp))
      }
    }

    // Rewind
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      PlaybackIconButton(
        imageVector = ListennIcons.FastRewind,
        contentDescription = stringResource(id = R.string.playback_action_rewind),
        enabled = !isLocked,
        tint = iconColor,
        onClick = onRewindClick,
        size = 48.dp,
      )
      Text(
        text = stringResource(R.string.duration_short_seconds, rewindTimeInSeconds),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = iconColor.copy(alpha = 0.85f),
      )
    }

    // Play/Pause
    PlayButton(
      playing = playing,
      fabSize = 72.dp,
      iconSize = 36.dp,
      containerColor = playButtonContainerColor,
      contentColor = playButtonContentColor,
      onPlayClick = onPlayClick,
    )

    // Fast Forward
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      PlaybackIconButton(
        imageVector = ListennIcons.FastForward,
        contentDescription = stringResource(id = R.string.playback_action_fast_forward),
        enabled = !isLocked,
        tint = iconColor,
        onClick = onFastForwardClick,
        size = 48.dp,
      )
      Text(
        text = stringResource(R.string.duration_short_seconds, fastForwardTimeInSeconds),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = iconColor.copy(alpha = 0.85f),
      )
    }

    if (showChapterNavigation) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        PlaybackIconButton(
          imageVector = ListennIcons.SkipNext,
          contentDescription = stringResource(id = R.string.playback_chapter_next),
          enabled = !isLocked,
          tint = iconColor,
          onClick = onSkipToNext,
          size = 40.dp,
        )
        Spacer(modifier = Modifier.height(14.dp))
      }
    }
  }
}
