package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.PlaybackBackgroundStyle
import io.github.falseavarice.listenn.core.ui.glassSurface
import io.github.falseavarice.listenn.features.playbackScreen.BookPlayViewState
import kotlin.time.Duration
import io.github.falseavarice.listenn.core.strings.R as StringsR

@Composable
internal fun BookPlayContent(
  contentPadding: PaddingValues,
  viewState: BookPlayViewState,
  bookId: BookId,
  onPlayClick: () -> Unit,
  onRewindClick: () -> Unit,
  onFastForwardClick: () -> Unit,
  onSkipToNext: () -> Unit,
  onSkipToPrevious: () -> Unit,
  onSeek: (Duration) -> Unit,
  onChapterSeek: (Duration) -> Unit,
  onQueueClick: () -> Unit,
  useLandscapeLayout: Boolean,
  onChapterClick: (Int) -> Unit = {},
) {
  val isCustomBackground = viewState.backgroundStyle != PlaybackBackgroundStyle.Solid
  val panelTint = if (isCustomBackground) Color(0xFF182239) else MaterialTheme.colorScheme.surfaceContainer
  val lightForeground = isCustomBackground || MaterialTheme.colorScheme.onSurface.luminance() > panelTint.luminance()
  val controls: @Composable () -> Unit = {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .glassSurface(tint = panelTint, opacity = 0.76f, elevation = 6.dp, lightForeground = lightForeground)
        .padding(vertical = 10.dp),
    ) {
      PlaybackProgress(
        viewState = viewState,
        isCustomBackground = isCustomBackground,
        onChapterClick = onChapterClick,
        onSeek = onSeek,
        onChapterSeek = onChapterSeek,
      )
      Spacer(modifier = Modifier.size(10.dp))
      PlaybackRow(
        playing = viewState.playing,
        showChapterNavigation = viewState.showPreviousNextButtons,
        isLocked = viewState.isLocked,
        isCustomBackground = isCustomBackground,
        rewindTimeInSeconds = viewState.rewindTimeInSeconds,
        fastForwardTimeInSeconds = viewState.fastForwardTimeInSeconds,
        onPlayClick = onPlayClick,
        onRewindClick = onRewindClick,
        onFastForwardClick = onFastForwardClick,
        onSkipToNext = onSkipToNext,
        onSkipToPrevious = onSkipToPrevious,
      )
    }
  }

  val swipeUpModifier = if (!viewState.isLocked && viewState.playerButtonVisibility.showQueue) {
    Modifier.pointerInput(onQueueClick) {
      var totalDrag = 0f
      var triggered = false
      detectVerticalDragGestures(
        onDragStart = {
          totalDrag = 0f
          triggered = false
        },
        onDragEnd = {
          if (!triggered && totalDrag < -40.dp.toPx()) {
            onQueueClick()
          }
          totalDrag = 0f
          triggered = false
        },
        onDragCancel = {
          totalDrag = 0f
          triggered = false
        },
        onVerticalDrag = { change, dragAmount ->
          change.consume()
          totalDrag += dragAmount
          if (!triggered && totalDrag < -50.dp.toPx()) {
            triggered = true
            onQueueClick()
          }
        },
      )
    }
  } else {
    Modifier
  }

  if (useLandscapeLayout) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(contentPadding)
        .then(swipeUpModifier),
    ) {
      CoverRow(
        bookId = bookId,
        cover = viewState.cover,
        onPlayClick = onPlayClick,
        sleepTimerState = viewState.sleepTimerState,
        modifier = Modifier
          .fillMaxHeight()
          .weight(1F)
          .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
      )
      Box(
        modifier = Modifier
          .weight(1f)
          .align(Alignment.CenterVertically)
          .padding(end = 12.dp, top = 4.dp, bottom = 4.dp)
          .verticalScroll(rememberScrollState()),
      ) {
        controls()
      }
    }
  } else {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .then(swipeUpModifier)
        .padding(top = contentPadding.calculateTopPadding())
        .navigationBarsPadding(),
    ) {
      CoverRow(
        bookId = bookId,
        onPlayClick = onPlayClick,
        cover = viewState.cover,
        sleepTimerState = viewState.sleepTimerState,
        modifier = Modifier
          .fillMaxWidth()
          .weight(1F)
          .padding(horizontal = 16.dp, vertical = 8.dp),
      )

      Box(modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp)) {
        controls()
      }
    }
  }
}

@Composable
private fun PlaybackProgress(
  viewState: BookPlayViewState,
  isCustomBackground: Boolean,
  onChapterClick: (Int) -> Unit,
  onSeek: (Duration) -> Unit,
  onChapterSeek: (Duration) -> Unit,
) {
  val showChapterProgress = viewState.hasChapters && viewState.playerButtonVisibility.showChapterBar
  SliderRow(
    label = stringResource(StringsR.string.playback_book_progress),
    duration = viewState.totalDuration,
    playedTime = viewState.totalPlayedTime,
    isCustomBackground = isCustomBackground,
    enabled = !viewState.isLocked,
    onSeek = onSeek,
    isCompact = showChapterProgress,
    playbackSpeed = viewState.playbackSpeed,
  )
  if (showChapterProgress) {
    Spacer(modifier = Modifier.size(8.dp))
    ChapterSliderRow(
      chapterName = viewState.chapterName,
      duration = viewState.duration,
      playedTime = viewState.playedTime,
      isCustomBackground = isCustomBackground,
      enabled = !viewState.isLocked,
      onSeek = onChapterSeek,
      playbackSpeed = viewState.playbackSpeed,
      chapters = viewState.chapters,
      backgroundStyle = viewState.backgroundStyle,
      onChapterClick = onChapterClick,
    )
  }
}
