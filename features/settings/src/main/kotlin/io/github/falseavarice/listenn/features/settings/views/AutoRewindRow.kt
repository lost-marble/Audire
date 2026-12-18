package io.github.falseavarice.listenn.features.settings.views

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import io.github.falseavarice.listenn.core.ui.GlassListItem
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons
import io.github.falseavarice.listenn.core.strings.R as StringsR

@Composable
internal fun AutoRewindRow(
  autoRewindInSeconds: Int,
  openAutoRewindDialog: () -> Unit,
) {
  GlassListItem(
    onClick = openAutoRewindDialog,
    leadingContent = {
      Icon(
        imageVector = ListennIcons.FastRewind,
        contentDescription = stringResource(StringsR.string.settings_playback_auto_rewind_title),
      )
    },
    supportingContent = {
      Text(
        text = LocalResources.current.getQuantityString(
          StringsR.plurals.duration_seconds,
          autoRewindInSeconds,
          autoRewindInSeconds,
        ),
      )
    },
  ) {
    Text(text = stringResource(StringsR.string.settings_playback_auto_rewind_title))
  }
}

@Composable
internal fun AutoRewindAmountDialog(
  currentSeconds: Int,
  onSecondsConfirm: (Int) -> Unit,
  onDismiss: () -> Unit,
) {
  TimeSettingDialog(
    title = stringResource(StringsR.string.settings_playback_auto_rewind_title),
    currentSeconds = currentSeconds,
    minSeconds = 0,
    maxSeconds = 20,
    textPluralRes = StringsR.plurals.duration_seconds,
    onSecondsConfirm = onSecondsConfirm,
    onDismiss = onDismiss,
  )
}
