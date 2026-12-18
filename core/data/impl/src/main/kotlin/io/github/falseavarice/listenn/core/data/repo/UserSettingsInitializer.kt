package io.github.falseavarice.listenn.core.data.repo

import android.app.Application
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.core.initializer.AppInitializer

@ContributesIntoSet(AppScope::class)
@Inject
public class UserSettingsInitializer(
  @Suppress("unused")
  private val userSettingsRepository: UserSettingsRepository,
) : AppInitializer {

  override fun onAppStart(application: Application) {
    // Eagerly pre-warms userSettingsRepository on app startup so all DataStore StateFlows are ready on Frame 0
  }
}
