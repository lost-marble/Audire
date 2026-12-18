package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.falseavarice.listenn.core.data.PlaybackBackgroundStyle
import io.github.falseavarice.listenn.core.data.PlayerButtonVisibility
import io.github.falseavarice.listenn.core.strings.R
import io.github.falseavarice.listenn.features.playbackScreen.BookPlayViewState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "en-rUS-w320dp-h480dp")
class PlaybackMenuTest {
  @get:Rule
  val compose = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun everyActionIsReachableOnASmallScreenWithLargeText() {
    val actions = listOf(
      R.string.queue_title,
      R.string.playback_speed_title,
      R.string.settings_player_controls_sleep_timer,
      R.string.settings_player_controls_bookmark,
      R.string.playback_menu_add_bookmark,
      R.string.playback_equalizer_title,
      R.string.playback_option_volume_boost,
      R.string.playback_option_skip_silence,
      R.string.playback_action_lock,
    )
    val invokedActions = mutableListOf<Int>()
    var closed = false
    compose.setContent {
      CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 1.3f)) {
        MaterialTheme {
          BookPlayAppBar(
            viewState = bookState,
            useLandscapeLayout = false,
            onQueueClick = { invokedActions += R.string.queue_title },
            onSpeedChangeClick = { invokedActions += R.string.playback_speed_title },
            onSleepTimerClick = { invokedActions += R.string.settings_player_controls_sleep_timer },
            onBookmarkClick = { invokedActions += R.string.settings_player_controls_bookmark },
            onAddBookmarkClick = { invokedActions += R.string.playback_menu_add_bookmark },
            onEqualizerClick = { invokedActions += R.string.playback_equalizer_title },
            onVolumeBoostClick = { invokedActions += R.string.playback_option_volume_boost },
            onSkipSilenceClick = { invokedActions += R.string.playback_option_skip_silence },
            onLockClick = { invokedActions += R.string.playback_action_lock },
            onCloseClick = { closed = true },
          )
        }
      }
    }

    compose.onNodeWithContentDescription(label(R.string.common_action_close)).assertIsDisplayed()
    compose.onNodeWithContentDescription(label(R.string.playback_menu)).assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
    for (action in actions) {
      compose.onNodeWithText(label(action)).assertDoesNotExist()
      openMenu()
      compose.onNodeWithText(label(action)).performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        .performTouchInput { click() }
      compose.onNodeWithText(label(action)).assertDoesNotExist()
    }
    assertEquals(actions, invokedActions)
    compose.onNodeWithContentDescription(label(R.string.common_action_close)).performTouchInput { click() }
    assertEquals(true, closed)
  }

  @Test
  @Config(qualifiers = "en-rUS-w480dp-h320dp-land")
  fun showsCurrentPlaybackSettingsInLandscape() {
    compose.setContent {
      MaterialTheme {
        BookPlayAppBar(
          viewState = bookState.copy(
            isLocked = true,
            playerButtonVisibility = PlayerButtonVisibility(showLock = false, showEqualizer = false),
            queueCount = 3,
            playbackSpeed = 1.25f,
            skipSilence = true,
            sleepTimerState = BookPlayViewState.SleepTimerViewState.Enabled.WithEndOfChapter,
          ),
          useLandscapeLayout = true,
          onQueueClick = {},
          onSpeedChangeClick = {},
          onSleepTimerClick = {},
          onBookmarkClick = {},
          onAddBookmarkClick = {},
          onEqualizerClick = {},
          onVolumeBoostClick = {},
          onSkipSilenceClick = {},
          onLockClick = {},
          onCloseClick = {},
        )
      }
    }

    openMenu(R.string.playback_menu_locked)
    compose.onNodeWithText(label(R.string.playback_action_unlock)).assertIsDisplayed()
    compose.onNodeWithText("3 books").assertIsDisplayed()
    compose.onNodeWithText("1.25×").assertIsDisplayed()
    compose.onNodeWithText(label(R.string.playback_menu_stop_timer)).assertIsDisplayed()
    compose.onNodeWithText(label(R.string.playback_equalizer_title)).assertDoesNotExist()
    compose.onNodeWithText(label(R.string.playback_option_skip_silence)).performScrollTo().assertIsOn()
  }

  private fun label(resource: Int): String = compose.activity.getString(resource)

  private fun openMenu(resource: Int = R.string.playback_menu) {
    compose.onNodeWithContentDescription(label(resource)).performTouchInput { click() }
  }

  private val bookState = BookPlayViewState(
    title = "An audiobook with a long title",
    chapterName = "Chapter one",
    showPreviousNextButtons = true,
    sleepTimerState = BookPlayViewState.SleepTimerViewState.Disabled,
    playedTime = Duration.ZERO,
    duration = 10.minutes,
    totalPlayedTime = Duration.ZERO,
    totalDuration = 30.minutes,
    playing = false,
    isLocked = false,
    backgroundStyle = PlaybackBackgroundStyle.Solid,
    cover = null,
    skipSilence = false,
  )
}
