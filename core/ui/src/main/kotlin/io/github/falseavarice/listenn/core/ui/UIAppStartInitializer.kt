package io.github.falseavarice.listenn.core.ui

import android.app.Application
import coil.Coil
import coil.ImageLoader
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import io.github.falseavarice.listenn.core.initializer.AppInitializer

@ContributesIntoSet(AppScope::class)
class UIAppStartInitializer : AppInitializer {

  override fun onAppStart(application: Application) {
    Coil.setImageLoader(
      ImageLoader.Builder(application)
        .addLastModifiedToFileCacheKey(false)
        .build(),
    )
  }
}
