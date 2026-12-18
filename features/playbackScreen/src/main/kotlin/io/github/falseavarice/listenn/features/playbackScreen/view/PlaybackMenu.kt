package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.strings.R
import io.github.falseavarice.listenn.core.ui.GlassDropdownMenu
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons
import io.github.falseavarice.listenn.features.playbackScreen.BookPlayViewState
import java.text.DecimalFormat

@Composable
internal fun PlaybackMenu(
  viewState: BookPlayViewState,
  onQueueClick: () -> Unit,
  onSleepTimerClick: () -> Unit,
  onBookmarkClick: () -> Unit,
  onAddBookmarkClick: () -> Unit,
  onSpeedChangeClick: () -> Unit,
  onSkipSilenceClick: () -> Unit,
  onVolumeBoostClick: () -> Unit,
  onEqualizerClick: () -> Unit,
  onLockClick: () -> Unit,
  tint: Color,
) {
  val controls = viewState.playerButtonVisibility
  var expanded by remember { mutableStateOf(false) }
  val dismissMenu = { expanded = false }
  Box {
    PlaybackIconButton(
      imageVector = if (expanded) ListennIcons.Close else ListennIcons.Menu,
      tint = tint,
      contentDescription = stringResource(
        if (viewState.isLocked) R.string.playback_menu_locked else R.string.playback_menu,
      ),
      onClick = { expanded = !expanded },
    )
    GlassDropdownMenu(
      expanded = expanded,
      onDismissRequest = dismissMenu,
      modifier = Modifier.widthIn(min = 240.dp),
    ) {
      if (viewState.isLocked) {
        PlaybackMenuItem(
          label = R.string.playback_action_unlock,
          icon = ListennIcons.Lock,
          onDismiss = dismissMenu,
          onClick = onLockClick,
        )
        HorizontalDivider()
      }
      if (controls.showQueue) {
        PlaybackMenuItem(
          label = R.string.queue_title,
          icon = ListennIcons.QueueMusic,
          onDismiss = dismissMenu,
          onClick = onQueueClick,
          trailingContent = {
            Text(pluralStringResource(R.plurals.playback_menu_queue_count, viewState.queueCount, viewState.queueCount))
          },
        )
      }
      if (controls.showSpeed) {
        val speedFormatter = remember { DecimalFormat("0.##×") }
        PlaybackMenuItem(
          label = R.string.playback_speed_title,
          icon = ListennIcons.Speed,
          onDismiss = dismissMenu,
          onClick = onSpeedChangeClick,
          trailingContent = { Text(speedFormatter.format(viewState.playbackSpeed)) },
        )
      }
      if (controls.showSleepTimer) {
        val timerActive = viewState.sleepTimerState is BookPlayViewState.SleepTimerViewState.Enabled
        PlaybackMenuItem(
          label = if (timerActive) R.string.playback_menu_stop_timer else R.string.settings_player_controls_sleep_timer,
          icon = if (timerActive) ListennIcons.BedtimeOff else ListennIcons.Bedtime,
          onDismiss = dismissMenu,
          onClick = onSleepTimerClick,
        )
      }
      if (controls.showBookmark) {
        PlaybackMenuItem(
          label = R.string.settings_player_controls_bookmark,
          icon = ListennIcons.CollectionsBookmark,
          onDismiss = dismissMenu,
          onClick = onBookmarkClick,
        )
        PlaybackMenuItem(
          label = R.string.playback_menu_add_bookmark,
          icon = ListennIcons.Add,
          onDismiss = dismissMenu,
          onClick = onAddBookmarkClick,
        )
      }

      if (controls.showQueue || controls.showSpeed || controls.showSleepTimer || controls.showBookmark) {
        HorizontalDivider()
      }
      if (controls.showEqualizer) {
        PlaybackMenuItem(
          label = R.string.playback_equalizer_title,
          icon = ListennIcons.Tune,
          onDismiss = dismissMenu,
          onClick = onEqualizerClick,
        )
      }
      PlaybackMenuItem(
        label = R.string.playback_option_volume_boost,
        icon = ListennIcons.VolumeUp,
        onDismiss = dismissMenu,
        onClick = onVolumeBoostClick,
      )
      PlaybackMenuItem(
        label = R.string.playback_option_skip_silence,
        icon = ListennIcons.FastForward,
        onDismiss = dismissMenu,
        onClick = onSkipSilenceClick,
        modifier = Modifier.semantics {
          role = Role.Checkbox
          toggleableState = if (viewState.skipSilence) ToggleableState.On else ToggleableState.Off
        },
        trailingContent = { Checkbox(checked = viewState.skipSilence, onCheckedChange = null) },
      )
      if (controls.showLock && !viewState.isLocked) {
        HorizontalDivider()
        PlaybackMenuItem(
          label = R.string.playback_action_lock,
          icon = ListennIcons.LockOpen,
          onDismiss = dismissMenu,
          onClick = onLockClick,
        )
      }
    }
  }
}

@Composable
private fun PlaybackMenuItem(
  @StringRes label: Int,
  icon: ImageVector,
  onDismiss: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  trailingContent: (@Composable () -> Unit)? = null,
) {
  DropdownMenuItem(
    modifier = modifier,
    text = { Text(stringResource(label)) },
    leadingIcon = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
    trailingIcon = trailingContent,
    onClick = {
      onDismiss()
      onClick()
    },
  )
}
