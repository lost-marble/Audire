package io.github.falseavarice.listenn.core.remoteconfig.api

import android.app.Application
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import io.github.falseavarice.listenn.core.common.DispatcherProvider
import io.github.falseavarice.listenn.core.common.MainScope
import io.github.falseavarice.listenn.core.initializer.AppInitializer
import kotlinx.coroutines.launch

@ContributesIntoSet(AppScope::class)
class LoadRemoteConfigOnAppStart(
  private val remoteConfig: RemoteConfig,
  dispatcherProvider: DispatcherProvider,
) : AppInitializer {

  private val mainScope = MainScope(dispatcherProvider)

  override fun onAppStart(application: Application) {
    mainScope.launch {
      remoteConfig.refresh()
    }
  }
}
