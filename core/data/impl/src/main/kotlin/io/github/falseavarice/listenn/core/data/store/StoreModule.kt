package io.github.falseavarice.listenn.core.data.store

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.data.BackButtonBehavior
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.BookSortOrder
import io.github.falseavarice.listenn.core.data.EndOfBookBehavior
import io.github.falseavarice.listenn.core.data.GridMode
import io.github.falseavarice.listenn.core.data.PlaybackBackgroundStyle
import io.github.falseavarice.listenn.core.data.PlayerButtonVisibility
import io.github.falseavarice.listenn.core.data.ThemeColor
import io.github.falseavarice.listenn.core.data.ThemeMode
import io.github.falseavarice.listenn.core.data.sleeptimer.SleepTimerPreference
import io.github.falseavarice.listenn.core.featureflag.FeatureFlagOverride
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonTransformingSerializer
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@ContributesTo(AppScope::class)
public interface StoreModule {

  @Provides
  @SingleIn(AppScope::class)
  private fun sharedPreferences(context: Application): SharedPreferences {
    return context.getSharedPreferences(
      "${context.packageName}_preferences",
      Context.MODE_PRIVATE,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @ThemeModeStore
  private fun themeMode(
    factory: ListennDataStoreFactory,
    application: Application,
    sharedPreferences: SharedPreferences,
  ): DataStore<ThemeMode> {
    return factory.create(
      serializer = ThemeMode.serializer(),
      fileName = "themeMode",
      defaultValue = ThemeMode.DynamicDark,
      migrations = listOf(
        LegacyDarkThemeMigration(application, sharedPreferences),
      ),
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @ThemeColorStore
  private fun themeColor(factory: ListennDataStoreFactory): DataStore<ThemeColor> {
    return factory.create(
      serializer = ThemeColor.serializer(),
      fileName = "themeColor",
      defaultValue = ThemeColor(),
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @AutoRewindAmountStore
  private fun autoRewindAmount(
    factory: ListennDataStoreFactory,
    sharedPreferences: SharedPreferences,
  ): DataStore<Int> {
    return factory.int(
      fileName = "autoRewind",
      defaultValue = 2,
      migrations = listOf(intPrefsDataMigration(sharedPreferences, "AUTO_REWIND")),
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @FadeOutStore
  private fun fadeOut(factory: ListennDataStoreFactory): DataStore<Duration> {
    return factory.create(
      fileName = "fadeOut",
      defaultValue = 10.seconds,
      serializer = Duration.serializer(),
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @RewindTimeStore
  private fun rewindTime(
    factory: ListennDataStoreFactory,
    sharedPreferences: SharedPreferences,
  ): DataStore<Int> {
    return factory.int(
      fileName = "seekTime",
      defaultValue = 20,
      migrations = listOf(intPrefsDataMigration(sharedPreferences, "SEEK_TIME")),
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @SeekTimeStore
  private fun seekTime(@RewindTimeStore rewindTimeStore: DataStore<Int>): DataStore<Int> = rewindTimeStore

  @Provides
  @SingleIn(AppScope::class)
  @FastForwardTimeStore
  private fun fastForwardTime(factory: ListennDataStoreFactory): DataStore<Int> {
    return factory.int(
      fileName = "fastForwardTime",
      defaultValue = 30,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @SleepTimerPreferenceStore
  private fun sleepTimerPreference(factory: ListennDataStoreFactory): DataStore<SleepTimerPreference> {
    return factory.create(
      serializer = SleepTimerPreference.Companion.serializer(),
      fileName = "sleepTime3",
      defaultValue = SleepTimerPreference.Default,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @GridModeStore
  private fun gridMode(
    factory: ListennDataStoreFactory,
    sharedPreferences: SharedPreferences,
  ): DataStore<GridMode> {
    return factory.create(
      GridMode.serializer(),
      GridMode.FOLLOW_DEVICE,
      "gridMode",
      migrations = listOf(
        PrefsDataMigration(
          sharedPreferences,
          key = "gridView",
          getFromSharedPreferences = {
            when (sharedPreferences.getString("gridView", null)) {
              "LIST" -> GridMode.LIST
              "GRID" -> GridMode.GRID
              else -> GridMode.FOLLOW_DEVICE
            }
          },
        ),
      ),
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @GridColumnCountStore
  private fun gridColumnCount(factory: ListennDataStoreFactory): DataStore<Int> {
    return factory.int(
      fileName = "gridColumnCount",
      defaultValue = 2,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @BookSortOrderStore
  private fun bookSortOrder(factory: ListennDataStoreFactory): DataStore<BookSortOrder> {
    return factory.create(
      serializer = BookSortOrder.serializer(),
      defaultValue = BookSortOrder.Default,
      fileName = "bookSortOrder",
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @OnboardingCompletedStore
  private fun onboardingCompleted(factory: ListennDataStoreFactory): DataStore<Boolean> {
    return factory.boolean("onboardingCompleted", defaultValue = false)
  }

  @Provides
  @SingleIn(AppScope::class)
  @CurrentBookStore
  private fun currentBook(factory: ListennDataStoreFactory): DataStore<BookId?> {
    return factory.create(
      serializer = BookId.serializer().nullable,
      fileName = "currentBook",
      defaultValue = null,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @AmountOfBatteryOptimizationRequestedStore
  private fun amountOfBatteryOptimizationsRequestedStore(factory: ListennDataStoreFactory): DataStore<Int> {
    return factory.int("amountOfBatteryOptimizationsRequestedStore", 0)
  }

  @Provides
  @SingleIn(AppScope::class)
  @ReviewDialogShownStore
  private fun reviewDialogShown(factory: ListennDataStoreFactory): DataStore<Boolean> {
    return factory.create(Boolean.serializer(), false, "reviewDialogShown")
  }

  @Provides
  @SingleIn(AppScope::class)
  @FolderPickerMovedDialogShownStore
  private fun folderPickerMovedDialogShown(factory: ListennDataStoreFactory): DataStore<Boolean> {
    return factory.boolean("folderPickerMovedDialogShow2n", defaultValue = false)
  }

  @Provides
  @SingleIn(AppScope::class)
  @AnalyticsConsentStore
  private fun analyticsConsent(factory: ListennDataStoreFactory): DataStore<Boolean> {
    return factory.boolean("analyticsConsent", defaultValue = false)
  }

  @Provides
  @SingleIn(AppScope::class)
  @DeveloperMenuUnlockedStore
  private fun developerMenuUnlocked(factory: ListennDataStoreFactory): DataStore<Boolean> {
    return factory.boolean("developerMenuUnlocked", defaultValue = false)
  }

  @Provides
  @SingleIn(AppScope::class)
  @FeatureFlagOverridesStore
  private fun featureFlagOverrides(factory: ListennDataStoreFactory): DataStore<Map<String, FeatureFlagOverride>> {
    return factory.create(
      serializer = MapSerializer(String.serializer(), StoredOverrideSerializer),
      defaultValue = emptyMap(),
      fileName = "featureFlagOverrides",
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @OpenLastBookOnStartupStore
  private fun openLastBookOnStartup(factory: ListennDataStoreFactory): DataStore<Boolean> {
    return factory.boolean("openLastBookOnStartup", defaultValue = false)
  }

  @Provides
  @SingleIn(AppScope::class)
  @PlaybackBackgroundStyleStore
  private fun playbackBackgroundStyle(factory: ListennDataStoreFactory): DataStore<PlaybackBackgroundStyle> {
    return factory.create(
      serializer = PlaybackBackgroundStyle.serializer(),
      fileName = "playbackBackgroundStyle",
      defaultValue = PlaybackBackgroundStyle.Default,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @PlayerButtonVisibilityStore
  private fun playerButtonVisibility(factory: ListennDataStoreFactory): DataStore<PlayerButtonVisibility> {
    return factory.create(
      serializer = PlayerButtonVisibility.serializer(),
      fileName = "playerButtonVisibility",
      defaultValue = PlayerButtonVisibility(),
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @PlayerLockedStore
  private fun playerLocked(factory: ListennDataStoreFactory): DataStore<Boolean> {
    return factory.boolean("playerLocked", defaultValue = false)
  }

  @Provides
  @SingleIn(AppScope::class)
  @BackButtonBehaviorStore
  private fun backButtonBehavior(factory: ListennDataStoreFactory): DataStore<BackButtonBehavior> {
    return factory.create(
      serializer = BackButtonBehavior.serializer(),
      fileName = "backButtonBehavior",
      defaultValue = BackButtonBehavior.BookOverview,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @EndOfBookBehaviorStore
  private fun endOfBookBehavior(factory: ListennDataStoreFactory): DataStore<EndOfBookBehavior> {
    return factory.create(
      serializer = EndOfBookBehavior.serializer(),
      fileName = "endOfBookBehavior",
      defaultValue = EndOfBookBehavior.DoNothing,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @BookQueueStore
  private fun bookQueue(factory: ListennDataStoreFactory): DataStore<List<BookId>> {
    return factory.create(
      serializer = kotlinx.serialization.builtins.ListSerializer(BookId.serializer()),
      fileName = "bookQueue",
      defaultValue = emptyList(),
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @OnlineCoverEnabledStore
  private fun onlineCoverEnabled(factory: ListennDataStoreFactory): DataStore<Boolean> {
    return factory.boolean(
      fileName = "onlineCoverEnabled",
      defaultValue = false,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @GroupByStatusStore
  private fun groupByStatus(factory: ListennDataStoreFactory): DataStore<Boolean> {
    return factory.boolean(
      fileName = "groupByStatus",
      defaultValue = false,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @CompletionThresholdStore
  private fun completionThreshold(factory: ListennDataStoreFactory): DataStore<Int> {
    return factory.int(
      fileName = "completionThreshold",
      defaultValue = 30,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @HideActiveBookInOverviewStore
  private fun hideActiveBookInOverview(factory: ListennDataStoreFactory): DataStore<Boolean> {
    return factory.boolean(
      fileName = "hideActiveBookInOverview",
      defaultValue = true,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @RememberSelectedCategoryStore
  private fun rememberSelectedCategory(factory: ListennDataStoreFactory): DataStore<Boolean> {
    return factory.boolean(
      fileName = "rememberSelectedCategory",
      defaultValue = false,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @LastSelectedCategoryStore
  private fun lastSelectedCategory(factory: ListennDataStoreFactory): DataStore<String?> {
    return factory.create(
      serializer = String.serializer().nullable,
      fileName = "lastSelectedCategory",
      defaultValue = null,
    )
  }
}

private class LegacyDarkThemeMigration(
  application: Application,
  private val sharedPreferences: SharedPreferences,
) : DataMigration<ThemeMode> {

  private val oldDataStoreFile = File(application.applicationContext.filesDir, "datastore/darkTheme")

  override suspend fun cleanUp() {
    oldDataStoreFile.delete()
    sharedPreferences.edit {
      remove("darkTheme")
    }
  }

  override suspend fun migrate(currentData: ThemeMode): ThemeMode {
    val legacyValue = when {
      oldDataStoreFile.exists() -> oldDataStoreFile.readText().trim().toBooleanStrictOrNull()
      sharedPreferences.contains("darkTheme") -> sharedPreferences.getBoolean("darkTheme", false)
      else -> null
    }
    return when (legacyValue) {
      true -> ThemeMode.Dark
      false -> ThemeMode.Light
      null -> currentData
    }
  }

  override suspend fun shouldMigrate(currentData: ThemeMode): Boolean {
    return oldDataStoreFile.exists() || sharedPreferences.contains("darkTheme")
  }
}

// Older Listenn versions persisted fully qualified class names in the JSON discriminator.
private object StoredOverrideSerializer : JsonTransformingSerializer<FeatureFlagOverride>(FeatureFlagOverride.serializer()) {
  override fun transformDeserialize(element: JsonElement): JsonElement {
    val value = element as? JsonObject ?: return element
    val type = value["type"] as? JsonPrimitive ?: return element
    return JsonObject(value + ("type" to JsonPrimitive(type.content.substringAfterLast('.'))))
  }
}
