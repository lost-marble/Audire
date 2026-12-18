package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.github.falseavarice.listenn.core.data.PlaybackBackgroundStyle
import io.github.falseavarice.listenn.core.ui.glassSurface
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons
import io.github.falseavarice.listenn.features.playbackScreen.BookPlayViewState.BookPlayChapter
import io.github.falseavarice.listenn.core.strings.R as StringsR

@Composable
internal fun ChapterPicker(
  expanded: Boolean,
  chapterName: String,
  chapters: List<BookPlayChapter>,
  backgroundStyle: PlaybackBackgroundStyle,
  width: Dp,
  onDismiss: () -> Unit,
  onChapterClick: (Int) -> Unit,
) {
  val visibility = remember { MutableTransitionState(false) }
  LaunchedEffect(expanded) {
    visibility.targetState = expanded
  }
  if (!expanded && !visibility.currentState && !visibility.targetState) return

  val density = LocalDensity.current
  val windowHeight = LocalWindowInfo.current.containerSize.height
  val maxHeight = with(density) { (windowHeight.toDp() * 0.6f).coerceAtMost(340.dp) }
  val margin = with(density) { 12.dp.roundToPx() }
  var pivot by remember { mutableStateOf(TransformOrigin.Center) }
  val positionProvider = remember(margin) { ChapterPickerPositionProvider(margin) { pivot = it } }

  Popup(
    popupPositionProvider = positionProvider,
    onDismissRequest = onDismiss,
    properties = PopupProperties(focusable = true),
  ) {
    AnimatedVisibility(
      visibleState = visibility,
      enter = fadeIn(tween(240)) + scaleIn(
        tween(300, easing = FastOutSlowInEasing),
        initialScale = 0.78f,
        transformOrigin = pivot,
      ),
      exit = fadeOut(tween(170)) + scaleOut(
        tween(220, easing = FastOutSlowInEasing),
        targetScale = 0.82f,
        transformOrigin = pivot,
      ),
    ) {
      ChapterList(
        chapterName = chapterName,
        chapters = chapters,
        backgroundStyle = backgroundStyle,
        onDismiss = onDismiss,
        onChapterClick = onChapterClick,
        modifier = Modifier.width(width).heightIn(max = maxHeight),
      )
    }
  }
}

internal class ChapterPickerPositionProvider(
  private val margin: Int,
  private val onPivotChanged: (TransformOrigin) -> Unit,
) : PopupPositionProvider {
  override fun calculatePosition(
    anchorBounds: IntRect,
    windowSize: IntSize,
    layoutDirection: LayoutDirection,
    popupContentSize: IntSize,
  ): IntOffset {
    val center = anchorBounds.center
    val roomX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
    val roomY = (windowSize.height - popupContentSize.height).coerceAtLeast(0)
    val insetX = margin.coerceAtMost(roomX / 2)
    val insetY = margin.coerceAtMost(roomY / 2)
    val x = (center.x - popupContentSize.width / 2).coerceIn(insetX, roomX - insetX)
    val y = (center.y - popupContentSize.height / 2).coerceIn(insetY, roomY - insetY)

    // Keep the scale centered on the selector even when the window edge shifts the panel.
    onPivotChanged(
      TransformOrigin(
        pivotFractionX = ((center.x - x).toFloat() / popupContentSize.width.coerceAtLeast(1)).coerceIn(0f, 1f),
        pivotFractionY = ((center.y - y).toFloat() / popupContentSize.height.coerceAtLeast(1)).coerceIn(0f, 1f),
      ),
    )
    return IntOffset(x, y)
  }
}

@Composable
private fun ChapterList(
  chapterName: String,
  chapters: List<BookPlayChapter>,
  backgroundStyle: PlaybackBackgroundStyle,
  onDismiss: () -> Unit,
  onChapterClick: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDarkSurface = when (backgroundStyle) {
    PlaybackBackgroundStyle.AmoledBlack -> true
    else -> {
      val surface = MaterialTheme.colorScheme.surfaceContainerHigh
      (0.299f * surface.red + 0.587f * surface.green + 0.114f * surface.blue) < 0.5f
    }
  }

  val containerColor = when (backgroundStyle) {
    PlaybackBackgroundStyle.AmoledBlack -> Color(0xFF121212)
    else -> MaterialTheme.colorScheme.surfaceContainerHigh
  }

  val onSurfaceColor = if (isDarkSurface) Color.White else MaterialTheme.colorScheme.onSurface
  val secondaryTextColor = if (isDarkSurface) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant

  val initialIndex = (chapters.indexOfFirst { it.active } - 1).coerceAtLeast(0)
  val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
  LaunchedEffect(chapters.isEmpty()) {
    if (chapters.isNotEmpty()) listState.scrollToItem(initialIndex)
  }

  val shape = MaterialTheme.shapes.large
  Surface(
    modifier = modifier.glassSurface(
      shape = shape,
      tint = containerColor,
      opacity = 0.98f,
      elevation = 12.dp,
      lightForeground = isDarkSurface,
    ),
    color = Color.Transparent,
    contentColor = onSurfaceColor,
    shape = shape,
  ) {
    Column {
      val closeLabel = stringResource(StringsR.string.playback_chapter_hide_list)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .fillMaxWidth()
          .clickable(role = Role.Button, onClickLabel = closeLabel, onClick = onDismiss)
          .padding(horizontal = 20.dp, vertical = 12.dp),
      ) {
        Text(
          text = chapterName,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = onSurfaceColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Icon(
          imageVector = ListennIcons.ExpandMore,
          contentDescription = null,
          tint = onSurfaceColor,
          modifier = Modifier.size(20.dp).rotate(180f),
        )
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        items(chapters, key = { it.number }) { chapter ->
          val isCurrent = chapter.active
          val itemBackgroundColor = if (isCurrent) {
            MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkSurface) 0.22f else 0.14f)
          } else {
            Color.Transparent
          }
          val textColor = if (isCurrent) {
            MaterialTheme.colorScheme.primary
          } else {
            onSurfaceColor
          }
          val subtitleColor = if (isCurrent) {
            MaterialTheme.colorScheme.primary
          } else {
            secondaryTextColor
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(itemBackgroundColor)
              .clickable { onChapterClick(chapter.number) }
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (isCurrent) {
              Icon(
                imageVector = ListennIcons.PlayArrow,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                  .size(16.dp)
                  .padding(end = 4.dp),
              )
            }

            Text(
              text = "${chapter.number}.",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
              color = subtitleColor,
              maxLines = 1,
              modifier = Modifier.padding(end = 8.dp),
            )
            Text(
              text = chapter.name,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
              color = textColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
              text = chapter.time,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
              color = subtitleColor,
            )
          }
        }
      }
    }
  }
}
