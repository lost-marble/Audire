package io.github.falseavarice.listenn.features.bookOverview.views

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.ui.glassSurface
import io.github.falseavarice.listenn.features.bookOverview.overview.BookOverviewCategory
import io.github.falseavarice.listenn.features.bookOverview.overview.BookOverviewItemViewState
import io.github.falseavarice.listenn.core.strings.R as StringsR

@Composable
internal fun StatusFilterChips(
  selectedCategory: BookOverviewCategory?,
  onCategorySelect: (BookOverviewCategory?) -> Unit,
  booksByCategory: Map<BookOverviewCategory, Map<BookId, State<BookOverviewItemViewState>>>,
  totalCount: Int,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()

  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalFadingEdge(scrollState, length = 28.dp)
      .horizontalScroll(scrollState)
      .padding(horizontal = 2.dp, vertical = 5.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    StatusFilterPill(
      label = stringResource(StringsR.string.library_category_all_title),
      count = totalCount,
      isSelected = selectedCategory == null,
      onClick = { onCategorySelect(null) },
    )
    val categories = listOf(
      BookOverviewCategory.STARTED,
      BookOverviewCategory.UNBEGUN,
      BookOverviewCategory.COMPLETED,
    )
    categories.forEach { category ->
      val count = booksByCategory[category]?.size ?: 0
      if (count > 0 || selectedCategory == category) {
        StatusFilterPill(
          label = stringResource(category.nameRes),
          count = count,
          isSelected = selectedCategory == category,
          onClick = {
            onCategorySelect(if (selectedCategory == category) null else category)
          },
        )
      }
    }
  }
}

private fun Modifier.horizontalFadingEdge(
  scrollState: ScrollState,
  length: Dp = 24.dp,
): Modifier = this
  .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
  .drawWithContent {
    drawContent()
    val lengthPx = length.toPx().coerceAtMost(size.width / 2f)
    val isLtr = layoutDirection == LayoutDirection.Ltr
    val fadeLeft = if (isLtr) scrollState.canScrollBackward else scrollState.canScrollForward
    val fadeRight = if (isLtr) scrollState.canScrollForward else scrollState.canScrollBackward

    if (fadeLeft) {
      drawRect(
        brush = Brush.horizontalGradient(
          colors = listOf(Color.Transparent, Color.Black),
          startX = 0f,
          endX = lengthPx,
        ),
        topLeft = Offset.Zero,
        size = Size(lengthPx, size.height),
        blendMode = BlendMode.DstIn,
      )
    }
    if (fadeRight) {
      drawRect(
        brush = Brush.horizontalGradient(
          colors = listOf(Color.Black, Color.Transparent),
          startX = size.width - lengthPx,
          endX = size.width,
        ),
        topLeft = Offset(size.width - lengthPx, 0f),
        size = Size(lengthPx, size.height),
        blendMode = BlendMode.DstIn,
      )
    }
  }

@Composable
private fun StatusFilterPill(
  label: String,
  count: Int,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val tint by animateColorAsState(
    targetValue = if (isSelected) colors.primaryContainer else colors.surfaceContainer,
    animationSpec = tween(180),
    label = "Library filter tint",
  )
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = Color.Transparent,
    contentColor = colors.onSurface,
    modifier = modifier
      .heightIn(min = 48.dp)
      .glassSurface(shape = CircleShape, tint = tint, opacity = 0.86f, selected = isSelected)
      .semantics { selected = isSelected },
  ) {
    Row(
      modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        color = if (isSelected) colors.onSurface else colors.onSurfaceVariant,
      )
      Surface(
        shape = CircleShape,
        color = colors.onSurface.copy(alpha = if (isSelected) 0.14f else 0.08f),
      ) {
        Text(
          text = count.toString(),
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = if (isSelected) colors.onSurface else colors.onSurfaceVariant,
        )
      }
    }
  }
}
