package io.github.falseavarice.listenn.core.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons
import io.github.falseavarice.listenn.core.strings.R as StringsR

@Composable
fun PlayButton(
  playing: Boolean,
  fabSize: Dp,
  iconSize: Dp,
  onPlayClick: () -> Unit,
  modifier: Modifier = Modifier,
  sharedElementModifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.primary,
  contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
  GlassButton(
    modifier = modifier
      .size(fabSize)
      .then(sharedElementModifier),
    onClick = onPlayClick,
    tint = containerColor,
    contentColor = contentColor,
    opacity = 0.96f,
    elevation = 5.dp,
  ) {
    Box(contentAlignment = Alignment.Center) {
      AnimatedContent(
        targetState = playing,
        transitionSpec = {
          val enter = fadeIn(tween(170)) + scaleIn(tween(190), initialScale = 0.78f)
          val exit = fadeOut(tween(120)) + scaleOut(tween(150), targetScale = 0.86f)
          enter togetherWith exit
        },
        label = "Play and pause icon",
      ) { isPlaying ->
        Icon(
          modifier = Modifier.size(iconSize),
          imageVector = if (isPlaying) ListennIcons.Pause else ListennIcons.PlayArrow,
          contentDescription = stringResource(
            id = if (isPlaying) StringsR.string.playback_action_pause else StringsR.string.playback_action_play,
          ),
        )
      }
    }
  }
}
