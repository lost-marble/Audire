package io.github.falseavarice.listenn.core.ui

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision

@Composable
internal fun Modifier.glassBackdrop(palette: CoverPalette?): Modifier {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.onSurface.luminance() > colors.surface.luminance()
  val base by animateColorAsState(
    targetValue = palette?.let { lerp(colors.background, it.shade, if (isDark) 0.16f else 0.10f) } ?: colors.background,
    animationSpec = tween(420),
  )
  val highlight by animateColorAsState(
    targetValue = (palette?.highlight ?: colors.primary).copy(alpha = if (isDark) 0.34f else 0.23f),
    animationSpec = tween(420),
  )
  val accent by animateColorAsState(
    targetValue = (palette?.accent ?: colors.tertiary).copy(alpha = if (isDark) 0.30f else 0.20f),
    animationSpec = tween(420),
  )

  return drawWithCache {
    val upperGlow = Brush.radialGradient(
      colors = listOf(highlight, highlight.copy(alpha = highlight.alpha * 0.45f), highlight.copy(alpha = 0f)),
      center = Offset(size.width * 0.12f, size.height * 0.16f),
      radius = (size.maxDimension * 0.72f).coerceAtLeast(1f),
    )
    val lowerGlow = Brush.radialGradient(
      colors = listOf(accent, accent.copy(alpha = accent.alpha * 0.45f), accent.copy(alpha = 0f)),
      center = Offset(size.width * 0.92f, size.height * 0.85f),
      radius = (size.maxDimension * 0.74f).coerceAtLeast(1f),
    )
    onDrawBehind {
      drawRect(base)
      if (palette != null || colors.background != Color.Black) {
        drawRect(upperGlow)
        drawRect(lowerGlow)
      }
    }
  }
}

@Composable
fun Modifier.coverGlassSurface(
  cover: String?,
  shape: Shape = MaterialTheme.shapes.medium,
  selected: Boolean = false,
  elevation: Dp = 0.dp,
): Modifier {
  val colors = MaterialTheme.colorScheme
  val palette = rememberCoverPalette(cover)
  val tint = if (selected) colors.primaryContainer else colors.surfaceContainer
  val start = palette?.let { lerp(tint, it.highlight, 0.30f) } ?: tint
  val middle = palette?.let { lerp(tint, it.accent, 0.21f) } ?: tint
  val end = palette?.let { lerp(tint, it.shade, 0.26f) } ?: tint
  val gradient = remember(palette, start, middle, end) {
    palette?.let { Brush.linearGradient(listOf(start, middle, end)) }
  }
  return glassSurface(
    shape = shape,
    tint = tint,
    selected = selected,
    elevation = elevation,
    gradient = gradient,
  )
}

@Composable
fun Modifier.glassSurface(
  shape: Shape = MaterialTheme.shapes.large,
  tint: Color = MaterialTheme.colorScheme.surfaceContainer,
  opacity: Float = 0.58f,
  elevation: Dp = 0.dp,
  selected: Boolean = false,
  lightForeground: Boolean = MaterialTheme.colorScheme.onSurface.luminance() > MaterialTheme.colorScheme.surface.luminance(),
  gradient: Brush? = null,
): Modifier {
  val rim = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = if (lightForeground) 0.34f else 0.94f)
  val shade = if (lightForeground) Color.White.copy(alpha = 0.085f) else Color.White.copy(alpha = 0.49f)
  val edge = if (lightForeground) Color.White.copy(alpha = 0.08f) else Color(0xFF617697).copy(alpha = 0.22f)
  val reflection = remember(shade) { Brush.verticalGradient(listOf(shade, Color.Transparent)) }
  val border = remember(rim, edge) { Brush.verticalGradient(listOf(rim, edge)) }

  return shadow(elevation, shape, clip = false)
    .clip(shape)
    .then(
      if (gradient == null) Modifier.background(tint.copy(alpha = tint.alpha * opacity)) else Modifier.background(gradient),
    )
    .background(reflection)
    .border(if (selected) 1.5.dp else 1.dp, border, shape)
}

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = MaterialTheme.shapes.large,
  tint: Color = MaterialTheme.colorScheme.surfaceContainer,
  selected: Boolean = false,
  content: @Composable ColumnScope.() -> Unit,
) {
  Surface(
    modifier = modifier.glassSurface(shape = shape, tint = tint, selected = selected),
    shape = shape,
    color = Color.Transparent,
    contentColor = MaterialTheme.colorScheme.onSurface,
  ) {
    Column(content = content)
  }
}

@Composable
fun GlassButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  tint: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
  contentColor: Color = MaterialTheme.colorScheme.onSurface,
  elevation: Dp = 0.dp,
  opacity: Float = 0.58f,
  content: @Composable () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.96f else 1f,
    animationSpec = tween(140),
    label = "Glass button press",
  )
  Surface(
    onClick = onClick,
    modifier = modifier
      .semantics { role = Role.Button }
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .glassSurface(
        shape = CircleShape,
        tint = tint,
        opacity = opacity,
        elevation = elevation,
        lightForeground = contentColor.luminance() > tint.luminance(),
      ),
    enabled = enabled,
    shape = CircleShape,
    color = Color.Transparent,
    contentColor = contentColor,
    interactionSource = interactionSource,
    content = content,
  )
}

@Composable
fun FrostedArtwork(
  cover: String,
  modifier: Modifier = Modifier,
  radius: Dp = 40.dp,
) {
  val context = LocalContext.current
  val supportsBlur = Build.VERSION.SDK_INT >= 31
  val request = remember(context, cover, supportsBlur, radius) {
    // A tiny filtered image supplies ambient colors on Android versions without RenderEffect.
    val imageSize = when {
      radius == 0.dp -> null
      supportsBlur -> 240
      else -> 12
    }
    ImageRequest.Builder(context)
      .data(cover)
      .apply { if (imageSize != null) size(imageSize, imageSize).precision(Precision.EXACT) }
      .crossfade(true)
      .build()
  }
  Box(modifier.clip(RectangleShape)) {
    AsyncImage(
      model = request,
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize().blur(radius, BlurredEdgeTreatment.Unbounded),
    )
  }
}

@Composable
fun GlassActionButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: (@Composable () -> Unit)? = null,
  text: @Composable () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  GlassButton(
    onClick = onClick,
    modifier = modifier,
    tint = colors.primary,
    contentColor = colors.onPrimary,
    opacity = 0.96f,
    elevation = 5.dp,
  ) {
    Row(
      modifier = Modifier.heightIn(min = 52.dp).padding(horizontal = 20.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      icon?.invoke()
      ProvideTextStyle(MaterialTheme.typography.labelLarge, text)
    }
  }
}
