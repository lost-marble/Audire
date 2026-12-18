package io.github.falseavarice.listenn.core.data.repo

import androidx.datastore.core.DataStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.common.DispatcherProvider
import io.github.falseavarice.listenn.core.common.MainScope
import io.github.falseavarice.listenn.core.data.BackButtonBehavior
import io.github.falseavarice.listenn.core.data.EndOfBookBehavior
import io.github.falseavarice.listenn.core.data.GridMode
import io.github.falseavarice.listenn.core.data.PlaybackBackgroundStyle
import io.github.falseavarice.listenn.core.data.ThemeColor
import io.github.falseavarice.listenn.core.data.ThemeMode
import io.github.falseavarice.listenn.core.data.sleeptimer.SleepTimerPreference
import io.github.falseavarice.listenn.core.data.store.AnalyticsConsentStore
import io.github.falseavarice.listenn.core.data.store.AutoRewindAmountStore
import io.github.falseavarice.listenn.core.data.store.BackButtonBehaviorStore
import io.github.falseavarice.listenn.core.data.store.CompletionThresholdStore
import io.github.falseavarice.listenn.core.data.store.DeveloperMenuUnlockedStore
import io.github.falseavarice.listenn.core.data.store.EndOfBookBehaviorStore
import io.github.falseavarice.listenn.core.data.store.FastForwardTimeStore
import io.github.falseavarice.listenn.core.data.store.GridModeStore
import io.github.falseavarice.listenn.core.data.store.HideActiveBookInOverviewStore
import io.github.falseavarice.listenn.core.data.store.LastSelectedCategoryStore
import io.github.falseavarice.listenn.core.data.store.OnlineCoverEnabledStore
import io.github.falseavarice.listenn.core.data.store.OpenLastBookOnStartupStore
import io.github.falseavarice.listenn.core.data.store.PlaybackBackgroundStyleStore
import io.github.falseavarice.listenn.core.data.store.RememberSelectedCategoryStore
import io.github.falseavarice.listenn.core.data.store.RewindTimeStore
import io.github.falseavarice.listenn.core.data.store.SleepTimerPreferenceStore
import io.github.falseavarice.listenn.core.data.store.ThemeColorStore
import io.github.falseavarice.listenn.core.data.store.ThemeModeStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
public class UserSettingsRepositoryImpl(
  @ThemeModeStore
  private val themeModeStore: DataStore<ThemeMode>,
  @ThemeColorStore
  private val themeColorStore: DataStore<ThemeColor>,
  @AutoRewindAmountStore
  private val autoRewindAmountStore: DataStore<Int>,
  @RewindTimeStore
  private val rewindTimeStore: DataStore<Int>,
  @FastForwardTimeStore
  private val fastForwardTimeStore: DataStore<Int>,
  @GridModeStore
  private val gridModeStore: DataStore<GridMode>,
  @SleepTimerPreferenceStore
  private val sleepTimerPreferenceStore: DataStore<SleepTimerPreference>,
  @AnalyticsConsentStore
  private val analyticsConsentStore: DataStore<Boolean>,
  @OpenLastBookOnStartupStore
  private val openLastBookOnStartupStore: DataStore<Boolean>,
  @OnlineCoverEnabledStore
  private val onlineCoverEnabledStore: DataStore<Boolean>,
  @PlaybackBackgroundStyleStore
  private val playbackBackgroundStyleStore: DataStore<PlaybackBackgroundStyle>,
  @BackButtonBehaviorStore
  private val backButtonBehaviorStore: DataStore<BackButtonBehavior>,
  @EndOfBookBehaviorStore
  private val endOfBookBehaviorStore: DataStore<EndOfBookBehavior>,
  @CompletionThresholdStore
  private val completionThresholdStore: DataStore<Int>,
  @HideActiveBookInOverviewStore
  private val hideActiveBookInOverviewStore: DataStore<Boolean>,
  @DeveloperMenuUnlockedStore
  private val developerMenuUnlockedStore: DataStore<Boolean>,
  @RememberSelectedCategoryStore
  private val rememberSelectedCategoryStore: DataStore<Boolean>,
  @LastSelectedCategoryStore
  private val lastSelectedCategoryStore: DataStore<String?>,
  dispatcherProvider: DispatcherProvider = DispatcherProvider(),
) : UserSettingsRepository {

  private val scope: CoroutineScope = MainScope(dispatcherProvider)

  override val themeMode: StateFlow<ThemeMode> = themeModeStore.data
    .stateIn(scope, SharingStarted.Eagerly, ThemeMode.DynamicDark)

  override val themeColor: StateFlow<ThemeColor> = themeColorStore.data
    .stateIn(scope, SharingStarted.Eagerly, ThemeColor())

  override val autoRewindAmount: StateFlow<Int> = autoRewindAmountStore.data
    .stateIn(scope, SharingStarted.Eagerly, 2)

  override val rewindTime: StateFlow<Int> = rewindTimeStore.data
    .stateIn(scope, SharingStarted.Eagerly, 20)

  override val fastForwardTime: StateFlow<Int> = fastForwardTimeStore.data
    .stateIn(scope, SharingStarted.Eagerly, 30)

  override val gridMode: StateFlow<GridMode> = gridModeStore.data
    .stateIn(scope, SharingStarted.Eagerly, GridMode.FOLLOW_DEVICE)

  override val sleepTimerPreference: StateFlow<SleepTimerPreference> = sleepTimerPreferenceStore.data
    .stateIn(scope, SharingStarted.Eagerly, SleepTimerPreference.Default)

  override val analyticsConsent: StateFlow<Boolean> = analyticsConsentStore.data
    .stateIn(scope, SharingStarted.Eagerly, false)

  override val openLastBookOnStartup: StateFlow<Boolean> = openLastBookOnStartupStore.data
    .stateIn(scope, SharingStarted.Eagerly, false)

  override val playbackBackgroundStyle: StateFlow<PlaybackBackgroundStyle> = playbackBackgroundStyleStore.data
    .stateIn(scope, SharingStarted.Eagerly, PlaybackBackgroundStyle.Default)

  override val backButtonBehavior: StateFlow<BackButtonBehavior> = backButtonBehaviorStore.data
    .stateIn(scope, SharingStarted.Eagerly, BackButtonBehavior.BookOverview)

  override val endOfBookBehavior: StateFlow<EndOfBookBehavior> = endOfBookBehaviorStore.data
    .stateIn(scope, SharingStarted.Eagerly, EndOfBookBehavior.DoNothing)

  override val developerMenuUnlocked: StateFlow<Boolean> = developerMenuUnlockedStore.data
    .stateIn(scope, SharingStarted.Eagerly, false)

  override val completionThreshold: StateFlow<Int> = completionThresholdStore.data
    .stateIn(scope, SharingStarted.Eagerly, 30)

  override val hideActiveBookInOverview: StateFlow<Boolean> = hideActiveBookInOverviewStore.data
    .stateIn(scope, SharingStarted.Eagerly, true)

  override val onlineCoverEnabled: StateFlow<Boolean> = onlineCoverEnabledStore.data
    .stateIn(scope, SharingStarted.Eagerly, false)

  override val rememberSelectedCategory: StateFlow<Boolean> = rememberSelectedCategoryStore.data
    .stateIn(scope, SharingStarted.Eagerly, false)

  override val lastSelectedCategory: StateFlow<String?> = lastSelectedCategoryStore.data
    .stateIn(scope, SharingStarted.Eagerly, null)

  override suspend fun setThemeMode(themeMode: ThemeMode) {
    themeModeStore.updateData { themeMode }
  }

  override suspend fun setThemeColor(themeColor: ThemeColor) {
    themeColorStore.updateData { themeColor }
  }

  override suspend fun setAutoRewindAmount(seconds: Int) {
    autoRewindAmountStore.updateData { seconds }
  }

  override suspend fun setRewindTime(seconds: Int) {
    rewindTimeStore.updateData { seconds }
  }

  override suspend fun setFastForwardTime(seconds: Int) {
    fastForwardTimeStore.updateData { seconds }
  }

  override suspend fun setGridMode(gridMode: GridMode) {
    gridModeStore.updateData { gridMode }
  }

  override suspend fun setSleepTimerPreference(preference: SleepTimerPreference) {
    sleepTimerPreferenceStore.updateData { preference }
  }

  override suspend fun setAnalyticsConsent(enabled: Boolean) {
    analyticsConsentStore.updateData { enabled }
  }

  override suspend fun setOpenLastBookOnStartup(enabled: Boolean) {
    openLastBookOnStartupStore.updateData { enabled }
  }

  override suspend fun setPlaybackBackgroundStyle(style: PlaybackBackgroundStyle) {
    playbackBackgroundStyleStore.updateData { style }
  }

  override suspend fun setBackButtonBehavior(behavior: BackButtonBehavior) {
    backButtonBehaviorStore.updateData { behavior }
  }

  override suspend fun setEndOfBookBehavior(behavior: EndOfBookBehavior) {
    endOfBookBehaviorStore.updateData { behavior }
  }

  override suspend fun setDeveloperMenuUnlocked(unlocked: Boolean) {
    developerMenuUnlockedStore.updateData { unlocked }
  }

  override suspend fun setOnlineCoverEnabled(enabled: Boolean) {
    onlineCoverEnabledStore.updateData { enabled }
  }

  override suspend fun setCompletionThreshold(seconds: Int) {
    completionThresholdStore.updateData { seconds }
  }

  override suspend fun setHideActiveBookInOverview(hide: Boolean) {
    hideActiveBookInOverviewStore.updateData { hide }
  }

  override suspend fun setRememberSelectedCategory(remember: Boolean) {
    rememberSelectedCategoryStore.updateData { remember }
  }

  override suspend fun setLastSelectedCategory(category: String?) {
    lastSelectedCategoryStore.updateData { category }
  }
}
