package io.github.falseavarice.listenn.core.logging.debug

import android.app.Application
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import io.github.falseavarice.listenn.core.initializer.AppInitializer
import io.github.falseavarice.listenn.core.logging.api.Logger

@ContributesIntoSet(AppScope::class)
class DebugLogWriterInitializer : AppInitializer {

  override fun onAppStart(application: Application) {
    Logger.install(DebugLogWriter())
  }
}
