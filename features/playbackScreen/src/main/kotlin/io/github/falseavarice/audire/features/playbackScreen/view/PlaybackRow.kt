package io.github.falseavarice.audire.features.playbackScreen.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.falseavarice.audire.core.strings.R
import io.github.falseavarice.audire.core.ui.PlayButton
import io.github.falseavarice.audire.core.ui.icons.AudireIcons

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
      TransportButton(
        icon = AudireIcons.SkipPrevious,
        label = stringResource(R.string.playback_chapter_previous),
        tint = iconColor,
        enabled = !isLocked,
        onClick = onSkipToPrevious,
      )
    }
    TransportButton(
      icon = AudireIcons.FastRewind,
      label = stringResource(R.string.playback_action_rewind),
      seconds = rewindTimeInSeconds,
      tint = iconColor,
      enabled = !isLocked,
      onClick = onRewindClick,
    )
    PlayButton(
      playing = playing,
      fabSize = 68.dp,
      iconSize = 36.dp,
      containerColor = playButtonContainerColor,
      contentColor = playButtonContentColor,
      onPlayClick = onPlayClick,
    )
    TransportButton(
      icon = AudireIcons.FastForward,
      label = stringResource(R.string.playback_action_fast_forward),
      seconds = fastForwardTimeInSeconds,
      tint = iconColor,
      enabled = !isLocked,
      onClick = onFastForwardClick,
    )
    if (showChapterNavigation) {
      TransportButton(
        icon = AudireIcons.SkipNext,
        label = stringResource(R.string.playback_chapter_next),
        tint = iconColor,
        enabled = !isLocked,
        onClick = onSkipToNext,
      )
    }
  }
}

@Composable
private fun TransportButton(
  icon: ImageVector,
  label: String,
  tint: Color,
  enabled: Boolean,
  onClick: () -> Unit,
  seconds: Int? = null,
) {
  val color = if (enabled) tint else tint.copy(alpha = 0.38f)
  Column(
    modifier = Modifier
      .clip(MaterialTheme.shapes.medium)
      .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
      .sizeIn(minWidth = 48.dp, minHeight = 56.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(if (seconds == null) 24.dp else 28.dp))
    if (seconds != null) {
      Text(
        text = stringResource(R.string.duration_short_seconds, seconds),
        style = MaterialTheme.typography.labelSmall,
        color = color,
      )
    }
  }
}
