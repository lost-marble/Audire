package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.data.PlaybackBackgroundStyle
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons
import io.github.falseavarice.listenn.features.playbackScreen.BookPlayViewState.BookPlayChapter
import kotlin.time.Duration
import io.github.falseavarice.listenn.core.strings.R as StringsR

@Composable
private fun ChapterTitleHeader(
  chapterName: String,
  isChaptersOpen: Boolean,
  isCustomBackground: Boolean,
  enabled: Boolean,
  onToggleChapters: () -> Unit,
) {
  val toggleLabel = stringResource(
    if (isChaptersOpen) StringsR.string.playback_chapter_hide_list else StringsR.string.playback_chapter_show_list,
  )
  val arrowRotation by animateFloatAsState(
    targetValue = if (isChaptersOpen) 180f else 0f,
    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
    label = "chapter_arrow_rotation",
  )

  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.small)
      .clickable(enabled = enabled, role = Role.Button, onClickLabel = toggleLabel, onClick = onToggleChapters)
      .padding(horizontal = 4.dp, vertical = 2.dp),
  ) {
    Text(
      text = chapterName,
      modifier = Modifier.weight(1f),
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      color = if (isCustomBackground) Color.White else MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.size(4.dp))
    Icon(
      imageVector = ListennIcons.ExpandMore,
      contentDescription = null,
      tint = if (isCustomBackground) Color.White else MaterialTheme.colorScheme.onSurface,
      modifier = Modifier
        .size(20.dp)
        .graphicsLayer {
          alpha = if (enabled) 1f else 0.38f
        }
        .rotate(arrowRotation),
    )
  }
}

@Composable
internal fun ChapterSliderRow(
  chapterName: String?,
  duration: Duration,
  playedTime: Duration,
  isCustomBackground: Boolean,
  enabled: Boolean,
  onSeek: (Duration) -> Unit,
  playbackSpeed: Float,
  chapters: List<BookPlayChapter>,
  backgroundStyle: PlaybackBackgroundStyle,
  onChapterClick: (Int) -> Unit,
) {
  var isChaptersOpen by rememberSaveable(enabled) { mutableStateOf(false) }
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(0.dp),
  ) {
    if (chapterName != null) {
      BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        ChapterTitleHeader(
          chapterName = chapterName,
          isChaptersOpen = isChaptersOpen,
          isCustomBackground = isCustomBackground,
          enabled = enabled,
          onToggleChapters = { isChaptersOpen = !isChaptersOpen },
        )
        ChapterPicker(
          expanded = isChaptersOpen,
          chapterName = chapterName,
          chapters = chapters,
          backgroundStyle = backgroundStyle,
          width = maxWidth.coerceAtMost(440.dp),
          onDismiss = { isChaptersOpen = false },
          onChapterClick = { number ->
            isChaptersOpen = false
            onChapterClick(number)
          },
        )
      }
    }
    SliderRow(
      label = stringResource(StringsR.string.playback_chapter_progress),
      duration = duration,
      playedTime = playedTime,
      isCustomBackground = isCustomBackground,
      enabled = enabled,
      onSeek = onSeek,
      playbackSpeed = playbackSpeed,
      allowDurationToggle = false,
    )
  }
}
