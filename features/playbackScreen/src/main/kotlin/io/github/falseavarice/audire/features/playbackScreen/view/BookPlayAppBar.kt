package io.github.falseavarice.audire.features.playbackScreen.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.falseavarice.audire.core.data.PlaybackBackgroundStyle
import io.github.falseavarice.audire.core.strings.R
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.features.playbackScreen.BookPlayViewState
import java.text.DecimalFormat

@Composable
internal fun BookPlayAppBar(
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
  onCloseClick: () -> Unit,
  useLandscapeLayout: Boolean,
) {
  val isCustomBackground = viewState.backgroundStyle != PlaybackBackgroundStyle.Solid
  val contentColor = if (isCustomBackground) Color.White else MaterialTheme.colorScheme.onSurface

  val appBarActions: @Composable RowScope.() -> Unit = {
    val controls = viewState.playerButtonVisibility
    if (!useLandscapeLayout && !viewState.isLocked) {
      if (controls.showSpeed) {
        val speed = remember(viewState.playbackSpeed) { DecimalFormat("0.##×").format(viewState.playbackSpeed) }
        val label = stringResource(R.string.playback_speed_title)
        TextButton(onClick = onSpeedChangeClick, modifier = Modifier.semantics { contentDescription = "$label, $speed" }) {
          Text(speed, color = contentColor, maxLines = 1)
        }
      }
      if (controls.showQueue) {
        IconButton(onClick = onQueueClick) {
          Icon(AudireIcons.QueueMusic, contentDescription = stringResource(R.string.queue_title), tint = contentColor)
        }
      }
    }
    PlaybackMenu(
      viewState = viewState,
      onQueueClick = onQueueClick,
      onSleepTimerClick = onSleepTimerClick,
      onBookmarkClick = onBookmarkClick,
      onAddBookmarkClick = onAddBookmarkClick,
      onSpeedChangeClick = onSpeedChangeClick,
      onSkipSilenceClick = onSkipSilenceClick,
      onVolumeBoostClick = onVolumeBoostClick,
      onEqualizerClick = onEqualizerClick,
      onLockClick = onLockClick,
      tint = contentColor,
    )
  }

  val appBarColors = TopAppBarDefaults.topAppBarColors(
    containerColor = Color.Transparent,
    scrolledContainerColor = Color.Transparent,
    navigationIconContentColor = contentColor,
    titleContentColor = contentColor,
    actionIconContentColor = contentColor,
  )

  Column {
    TopAppBar(
      modifier = Modifier.padding(horizontal = 8.dp),
      colors = appBarColors,
      expandedHeight = 54.dp,
      navigationIcon = {
        CloseIcon(onCloseClick, tint = contentColor)
      },
      actions = appBarActions,
      title = {
        if (useLandscapeLayout) {
          AppBarTitle(viewState.title, maxLines = 1, color = contentColor)
        }
      },
    )
    if (!useLandscapeLayout) {
      AppBarTitle(
        title = viewState.title,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        textAlign = TextAlign.Center,
        color = contentColor,
      )
    }
  }
}
