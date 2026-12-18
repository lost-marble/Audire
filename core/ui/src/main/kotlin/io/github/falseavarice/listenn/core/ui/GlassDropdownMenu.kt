package io.github.falseavarice.listenn.core.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties

@Composable
fun GlassDropdownMenu(
  expanded: Boolean,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val visibility = remember { MutableTransitionState(false) }
  LaunchedEffect(expanded) {
    visibility.targetState = expanded
  }
  val transition = rememberTransition(visibility, label = "Glass menu")
  val progress = transition.animateFloat(
    transitionSpec = {
      tween(
        durationMillis = if (targetState) 340 else 230,
        easing = CubicBezierEasing(0.18f, 0.32f, 0.28f, 1f),
      )
    },
    label = "Menu expansion",
  ) { open -> if (open) 1f else 0f }

  if (expanded || visibility.currentState || visibility.targetState) {
    val gap = with(LocalDensity.current) { 5.dp.roundToPx() }
    var anchor by remember { mutableStateOf(MenuAnchor()) }
    val positionProvider = remember(gap) {
      GlassMenuPositionProvider(gap) { anchor = it }
    }

    Popup(
      popupPositionProvider = positionProvider,
      onDismissRequest = onDismissRequest,
      properties = PopupProperties(focusable = expanded),
    ) {
      val shape = MaterialTheme.shapes.large
      Surface(
        modifier = modifier
          .graphicsLayer {
            val fraction = progress.value
            val startScaleX = (anchor.size.width / size.width.coerceAtLeast(1f)).coerceIn(0.12f, 0.68f)
            val startScaleY = (anchor.size.height / size.height.coerceAtLeast(1f)).coerceIn(0.10f, 0.66f)
            alpha = (fraction * 1.35f).coerceAtMost(1f)
            scaleX = startScaleX + (1f - startScaleX) * fraction
            scaleY = startScaleY + (1f - startScaleY) * fraction
            translationX = anchor.translation.x * (1f - fraction)
            translationY = anchor.translation.y * (1f - fraction)
            transformOrigin = anchor.origin
          }
          .glassSurface(shape = shape, opacity = 0.96f, elevation = 10.dp),
        shape = shape,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ) {
        Column(
          modifier = Modifier
            .width(IntrinsicSize.Max)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
          content = content,
        )
      }
    }
  }
}

private data class MenuAnchor(
  val size: IntSize = IntSize.Zero,
  val origin: TransformOrigin = TransformOrigin.Center,
  val translation: Offset = Offset.Zero,
)

private class GlassMenuPositionProvider(
  private val gap: Int,
  private val onAnchorChanged: (MenuAnchor) -> Unit,
) : PopupPositionProvider {

  override fun calculatePosition(
    anchorBounds: IntRect,
    windowSize: IntSize,
    layoutDirection: LayoutDirection,
    popupContentSize: IntSize,
  ): IntOffset {
    val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
    val maxY = (windowSize.height - popupContentSize.height).coerceAtLeast(0)
    val right = anchorBounds.right - popupContentSize.width
    val left = anchorBounds.left
    val preferredX = if (layoutDirection == LayoutDirection.Ltr) right else left
    val alternateX = if (layoutDirection == LayoutDirection.Ltr) left else right
    val x = (if (preferredX in 0..maxX) preferredX else alternateX).coerceIn(0, maxX)

    val below = anchorBounds.bottom + gap
    val above = anchorBounds.top - popupContentSize.height - gap
    val y = when {
      below <= maxY -> below
      above >= 0 -> above
      windowSize.height - anchorBounds.bottom >= anchorBounds.top -> below
      else -> above
    }.coerceIn(0, maxY)

    val anchorCenter = anchorBounds.center
    val pivotX = (anchorCenter.x - x).coerceIn(0, popupContentSize.width)
    val pivotY = (anchorCenter.y - y).coerceIn(0, popupContentSize.height)
    onAnchorChanged(
      MenuAnchor(
        size = IntSize(anchorBounds.width, anchorBounds.height),
        origin = TransformOrigin(
          pivotX.toFloat() / popupContentSize.width.coerceAtLeast(1),
          pivotY.toFloat() / popupContentSize.height.coerceAtLeast(1),
        ),
        translation = Offset((anchorCenter.x - x - pivotX).toFloat(), (anchorCenter.y - y - pivotY).toFloat()),
      ),
    )
    return IntOffset(x, y)
  }
}
