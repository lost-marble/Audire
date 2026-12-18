package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.data.PlaybackBackgroundStyle
import io.github.falseavarice.listenn.core.ui.FrostedArtwork
import io.github.falseavarice.listenn.core.ui.rememberCoverPalette

private val PlayerBackdrop = Color(0xFF0B101C)

@Composable
internal fun PlaybackBackground(
  cover: String?,
  style: PlaybackBackgroundStyle,
) {
  val base = when (style) {
    PlaybackBackgroundStyle.Solid -> MaterialTheme.colorScheme.background
    PlaybackBackgroundStyle.AmoledBlack -> Color.Black
    else -> PlayerBackdrop
  }

  Box(modifier = Modifier.fillMaxSize().background(base)) {
    when (style) {
      PlaybackBackgroundStyle.BlurredCover, PlaybackBackgroundStyle.DimmedCover, PlaybackBackgroundStyle.Glassmorphism -> {
        if (cover != null) {
          val radius = when (style) {
            PlaybackBackgroundStyle.DimmedCover -> 0.dp
            PlaybackBackgroundStyle.Glassmorphism -> 46.dp
            else -> 64.dp
          }
          val tint = when (style) {
            PlaybackBackgroundStyle.DimmedCover -> 0.80f
            PlaybackBackgroundStyle.Glassmorphism -> 0.55f
            else -> 0.65f
          }

          val palette = if (style == PlaybackBackgroundStyle.DimmedCover) null else rememberCoverPalette(cover)
          val top by animateColorAsState(palette?.let { lerp(PlayerBackdrop, it.accent, 0.24f) } ?: PlayerBackdrop, tween(420))
          val middle by animateColorAsState(palette?.let { lerp(PlayerBackdrop, it.highlight, 0.14f) } ?: PlayerBackdrop, tween(420))
          val bottom by animateColorAsState(palette?.let { lerp(PlayerBackdrop, it.shade, 0.32f) } ?: PlayerBackdrop, tween(420))

          FrostedArtwork(cover = cover, modifier = Modifier.matchParentSize(), radius = radius)
          Box(
            modifier = Modifier.matchParentSize().background(
              Brush.verticalGradient(
                0f to top.copy(alpha = maxOf(0.78f, tint)),
                0.42f to middle.copy(alpha = tint),
                1f to bottom.copy(alpha = maxOf(0.86f, tint)),
              ),
            ),
          )
        }
      }
      PlaybackBackgroundStyle.DynamicGradient, PlaybackBackgroundStyle.AmbientColors -> {
        PaletteBackdrop(cover, radial = style == PlaybackBackgroundStyle.AmbientColors)
      }
      PlaybackBackgroundStyle.Solid, PlaybackBackgroundStyle.AmoledBlack -> Unit
    }
  }
}

@Composable
private fun PaletteBackdrop(
  cover: String?,
  radial: Boolean,
) {
  val palette = rememberCoverPalette(cover)
  val start by animateColorAsState(
    palette?.let { lerp(PlayerBackdrop, it.highlight, 0.28f) } ?: PlayerBackdrop,
    tween(450),
    label = "Artwork highlight",
  )
  val end by animateColorAsState(
    palette?.let { lerp(PlayerBackdrop, it.accent, 0.24f) } ?: PlayerBackdrop,
    tween(450),
    label = "Artwork shadow",
  )
  val gradient = if (radial) {
    Brush.radialGradient(listOf(start, end, PlayerBackdrop))
  } else {
    Brush.verticalGradient(listOf(start, end, PlayerBackdrop))
  }
  Box(modifier = Modifier.fillMaxSize().background(gradient))
}
