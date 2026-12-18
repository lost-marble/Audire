package io.github.falseavarice.listenn.features.onboarding.explanation

import androidx.navigation3.runtime.NavEntry
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.NavEntryProvider

@ContributesTo(AppScope::class)
interface OnboardingExplanationProvider {

  val onboardingExplanationViewModel: OnboardingExplanationViewModel

  @Provides
  @IntoSet
  fun onboardingExplanationNavEntryProvider(): NavEntryProvider<*> = NavEntryProvider<Destination.OnboardingExplanation> { key ->
    NavEntry(key) {
      OnboardingExplanation()
    }
  }
}
