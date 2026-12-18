package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.ui.formatTime
import kotlin.time.Duration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SliderRow(
  label: String,
  duration: Duration,
  playedTime: Duration,
  isCustomBackground: Boolean,
  enabled: Boolean,
  onSeek: (Duration) -> Unit,
  isCompact: Boolean = false,
  allowDurationToggle: Boolean = true,
  playbackSpeed: Float = 1F,
) {
  val surfaceColor = MaterialTheme.colorScheme.surface
  val isDark = isCustomBackground || (0.299f * surfaceColor.red + 0.587f * surfaceColor.green + 0.114f * surfaceColor.blue) < 0.5f

  val labelColor = (if (isDark) Color.White else MaterialTheme.colorScheme.onSurface).copy(
    alpha = if (isCompact) 0.75f else 0.85f,
  )
  val trackBackgroundColor = if (isDark) {
    Color.White.copy(alpha = if (isCompact) 0.18f else 0.22f)
  } else {
    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isCompact) 0.6f else 0.7f)
  }
  val activeProgressColor = if (isDark) {
    Color.White.copy(alpha = if (isCompact) 0.88f else 1f)
  } else {
    MaterialTheme.colorScheme.primary.copy(alpha = if (isCompact) 0.85f else 1f)
  }

  var showTotalDuration by remember { mutableStateOf(false) }
  val playbackAdjustedDuration = duration.atPlaybackSpeed(playbackSpeed)
  val trackHeight = if (isCompact) 6.dp else 10.dp
  val trackRadius = if (isCompact) 3.dp else 5.dp
  val sliderHeight = 32.dp
  val canSeek = enabled && duration > Duration.ZERO

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp),
  ) {
    Text(text = label, style = MaterialTheme.typography.labelMedium, color = labelColor)
    var localValue by remember { mutableStateOf<Float?>(null) }
    val interactionSource = remember { MutableInteractionSource() }
    val dragging by interactionSource.collectIsDraggedAsState()

    val pendingValue = localValue
    val currentDisplayTime = if (dragging && pendingValue != null) {
      duration * pendingValue.toDouble()
    } else {
      playedTime
    }

    val sliderValue = if (dragging && pendingValue != null) {
      pendingValue
    } else if (duration > Duration.ZERO) {
      (playedTime / duration).toFloat()
        .coerceIn(0F, 1F)
    } else {
      0F
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(sliderHeight),
      contentAlignment = Alignment.Center,
    ) {
      // Custom full-width track background
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(trackHeight)
          .background(
            color = trackBackgroundColor,
            shape = RoundedCornerShape(trackRadius),
          ),
      )

      // Custom progress track
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(trackHeight),
        contentAlignment = Alignment.CenterStart,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(sliderValue)
            .fillMaxHeight()
            .background(
              color = activeProgressColor,
              shape = RoundedCornerShape(
                topStart = trackRadius,
                bottomStart = trackRadius,
                topEnd = 0.dp,
                bottomEnd = 0.dp,
              ),
            ),
        )
      }

      // The custom fill is drawn below the interactive slider.
      Slider(
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
        interactionSource = interactionSource,
        enabled = canSeek,
        value = sliderValue,
        onValueChange = {
          localValue = it
        },
        onValueChangeFinished = {
          localValue?.let { onSeek(duration * it.toDouble()) }
          localValue = null
        },
        colors = SliderDefaults.colors(
          activeTrackColor = Color.Transparent,
          inactiveTrackColor = Color.Transparent,
          disabledActiveTrackColor = Color.Transparent,
          disabledInactiveTrackColor = Color.Transparent,
          thumbColor = Color.Transparent,
        ),
        thumb = {
          Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) {
            Box(
              Modifier.size(if (dragging) 16.dp else 12.dp)
                .background(activeProgressColor.copy(alpha = if (canSeek) 1f else 0.38f), CircleShape),
            )
          }
        },
      )
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      // Left: Total elapsed
      Text(
        text = formatTime(currentDisplayTime.inWholeMilliseconds, duration.inWholeMilliseconds),
        style = if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyMedium,
        fontWeight = if (isCompact) FontWeight.Medium else FontWeight.SemiBold,
        color = labelColor,
      )

      // Right: Remaining OR Total duration (Toggleable)
      Text(
        modifier = Modifier.clickable(enabled = allowDurationToggle) {
          showTotalDuration = !showTotalDuration
        },
        text = if (allowDurationToggle && showTotalDuration) {
          formatTime(
            playbackAdjustedDuration.inWholeMilliseconds,
            playbackAdjustedDuration.inWholeMilliseconds,
          )
        } else {
          val remainingTime = (duration - currentDisplayTime).atPlaybackSpeed(playbackSpeed)
          "-${formatTime(remainingTime.inWholeMilliseconds, playbackAdjustedDuration.inWholeMilliseconds)}"
        },
        style = if (isCompact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyMedium,
        fontWeight = if (isCompact) FontWeight.Medium else FontWeight.SemiBold,
        color = labelColor,
      )
    }
  }
}

internal fun Duration.atPlaybackSpeed(playbackSpeed: Float): Duration {
  require(playbackSpeed > 0F) {
    "Playback speed must be positive"
  }
  return this / playbackSpeed.toDouble()
}
