package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals

class ChapterPickerPositionProviderTest {
  @Test
  fun centersPickerOverChapterSelector() {
    var pivot = TransformOrigin(0f, 0f)
    val positionProvider = ChapterPickerPositionProvider(margin = 12) { pivot = it }

    val position = positionProvider.calculatePosition(
      anchorBounds = IntRect(24, 440, 376, 472),
      windowSize = IntSize(400, 800),
      layoutDirection = LayoutDirection.Ltr,
      popupContentSize = IntSize(320, 240),
    )

    assertEquals(IntOffset(40, 336), position)
    assertEquals(TransformOrigin.Center, pivot)
  }

  @Test
  fun keepsPickerInsideWindowAndScalesFromSelectorNearBottom() {
    var pivot = TransformOrigin.Center
    val positionProvider = ChapterPickerPositionProvider(margin = 12) { pivot = it }

    val position = positionProvider.calculatePosition(
      anchorBounds = IntRect(24, 744, 376, 776),
      windowSize = IntSize(400, 800),
      layoutDirection = LayoutDirection.Ltr,
      popupContentSize = IntSize(320, 240),
    )

    assertEquals(IntOffset(40, 548), position)
    assertEquals(TransformOrigin(0.5f, 212f / 240f), pivot)
  }
}
