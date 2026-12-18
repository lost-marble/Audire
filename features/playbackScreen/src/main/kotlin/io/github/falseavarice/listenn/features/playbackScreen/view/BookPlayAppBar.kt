package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.data.PlaybackBackgroundStyle
import io.github.falseavarice.listenn.features.playbackScreen.BookPlayViewState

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
        modifier = Modifier.padding(horizontal = 20.dp),
        color = contentColor,
      )
    }
  }
}
