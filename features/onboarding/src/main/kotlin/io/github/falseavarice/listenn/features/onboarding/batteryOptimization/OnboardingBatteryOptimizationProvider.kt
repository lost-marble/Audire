package io.github.falseavarice.listenn.features.onboarding.batteryOptimization

import androidx.navigation3.runtime.NavEntry
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.NavEntryProvider

@ContributesTo(AppScope::class)
interface OnboardingBatteryOptimizationProvider {

  val onboardingBatteryOptimizationViewModel: OnboardingBatteryOptimizationViewModel

  @Provides
  @IntoSet
  fun onboardingBatteryOptimizationNavEntryProvider(): NavEntryProvider<*> =
    NavEntryProvider<Destination.OnboardingBatteryOptimization> { key ->
      NavEntry(key) {
        OnboardingBatteryOptimization()
      }
    }
}
