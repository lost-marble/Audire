package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.ui.GlassButton

@Composable
internal fun PlaybackIconButton(
  imageVector: ImageVector,
  contentDescription: String?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  tint: Color = MaterialTheme.colorScheme.onSurface,
  size: Dp = 48.dp,
) {
  GlassButton(
    onClick = onClick,
    modifier = modifier.size(size),
    enabled = enabled,
    tint = if (tint.luminance() > 0.5f) Color(0xFF303B51) else Color(0xFFF0F5FD),
    contentColor = tint,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Crossfade(imageVector, animationSpec = tween(180), label = "Player control icon") { icon ->
        Icon(
          imageVector = icon,
          contentDescription = if (icon == imageVector) contentDescription else null,
          tint = tint.copy(alpha = if (enabled) 1f else 0.38f),
          modifier = Modifier.size(24.dp),
        )
      }
    }
  }
}
