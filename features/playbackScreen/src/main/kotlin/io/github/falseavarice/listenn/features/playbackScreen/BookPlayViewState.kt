package io.github.falseavarice.listenn.features.playbackScreen

import androidx.compose.runtime.Immutable
import io.github.falseavarice.listenn.core.data.PlaybackBackgroundStyle
import io.github.falseavarice.listenn.core.data.PlayerButtonVisibility
import io.github.falseavarice.listenn.core.playback.misc.Decibel
import io.github.falseavarice.listenn.features.sleepTimer.SleepTimerViewState
import kotlin.time.Duration

@Immutable
data class BookPlayViewState(
  val chapterName: String?,
  val showPreviousNextButtons: Boolean,
  val hasChapters: Boolean = showPreviousNextButtons,
  val title: String,
  val sleepTimerState: SleepTimerViewState,
  val playedTime: Duration,
  val duration: Duration,
  val totalPlayedTime: Duration,
  val totalDuration: Duration,
  val playing: Boolean,
  val isLocked: Boolean,
  val backgroundStyle: PlaybackBackgroundStyle,
  val cover: String?,
  val skipSilence: Boolean,
  val rewindTimeInSeconds: Int = 20,
  val fastForwardTimeInSeconds: Int = 30,
  val playerButtonVisibility: PlayerButtonVisibility = PlayerButtonVisibility(),
  val queueCount: Int = 0,
  val chapters: List<BookPlayChapter> = emptyList(),
  val playbackSpeed: Float = 1F,
) {

  @Immutable
  data class BookPlayChapter(
    val number: Int,
    val name: String,
    val active: Boolean,
    val time: String,
  )

  sealed interface SleepTimerViewState {
    data object Disabled : SleepTimerViewState

    sealed interface Enabled : SleepTimerViewState {
      data object WithEndOfChapter : Enabled

      @JvmInline
      value class WithDuration(val leftDuration: Duration) : Enabled
    }
  }

  init {
    require(duration > Duration.ZERO) {
      "Duration must be positive in $this"
    }
    require(playbackSpeed > 0F) {
      "Playback speed must be positive in $this"
    }
  }
}

internal sealed interface BookPlayDialogViewState {
  data class SpeedDialog(val speed: Float) : BookPlayDialogViewState {

    val maxSpeed: Float get() = if (speed < 2F) 2F else 3.5F
  }

  data class VolumeGainDialog(
    val gain: Decibel,
    val valueFormatted: String,
    val maxGain: Decibel,
  ) : BookPlayDialogViewState

  data class SelectChapterDialog(val items: List<ItemViewState>) : BookPlayDialogViewState {

    data class ItemViewState(
      val number: Int,
      val name: String,
      val active: Boolean,
      val time: String,
    )
  }

  @JvmInline
  value class SleepTimer(val viewState: SleepTimerViewState) : BookPlayDialogViewState

  data class EqualizerDialog(val bands: List<Int>) : BookPlayDialogViewState

  data class QueueSheet(
    val currentBook: io.github.falseavarice.listenn.core.data.Book?,
    val queueItems: List<io.github.falseavarice.listenn.core.data.Book>,
  ) : BookPlayDialogViewState
}
