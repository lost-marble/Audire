package io.github.falseavarice.audire.app.di

import android.app.Application
import android.content.Context
import android.os.PowerManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.audire.app.misc.AppInfoProviderImpl
import io.github.falseavarice.audire.app.misc.MainActivityIntentProviderImpl
import io.github.falseavarice.audire.core.common.AppInfoProvider
import io.github.falseavarice.audire.core.common.DispatcherProvider
import io.github.falseavarice.audire.core.common.MainScope
import io.github.falseavarice.audire.core.playback.notification.MainActivityIntentProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.json.Json
import java.time.Clock

@ContributesTo(AppScope::class)
interface AndroidModule {

  @Provides
  fun provideContext(app: Application): Context = app

  @Provides
  fun coroutineScope(dispatcherProvider: DispatcherProvider): CoroutineScope = MainScope(dispatcherProvider)

  @Provides
  @SingleIn(AppScope::class)
  fun providePowerManager(context: Context): PowerManager {
    return context.getSystemService(Context.POWER_SERVICE) as PowerManager
  }

  @Provides
  fun toToBookIntentProvider(impl: MainActivityIntentProviderImpl): MainActivityIntentProvider = impl

  @Provides
  fun applicationIdProvider(impl: AppInfoProviderImpl): AppInfoProvider = impl

  @Provides
  @SingleIn(AppScope::class)
  fun json(): Json {
    return Json.Default
  }

  @Provides
  @SingleIn(AppScope::class)
  fun dispatcherProvider(): DispatcherProvider {
    return DispatcherProvider()
  }

  @Provides
  fun clock(): Clock = Clock.systemDefaultZone()
}
