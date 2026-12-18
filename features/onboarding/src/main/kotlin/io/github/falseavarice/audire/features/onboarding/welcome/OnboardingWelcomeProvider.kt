package io.github.falseavarice.audire.features.onboarding.welcome

import androidx.navigation3.runtime.NavEntry
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import io.github.falseavarice.audire.navigation.Destination
import io.github.falseavarice.audire.navigation.NavEntryProvider
import io.github.falseavarice.audire.navigation.Navigator

@ContributesTo(AppScope::class)
interface OnboardingWelcomeProvider {

  val onboardingWelcomeViewModel: OnboardingWelcomeViewModel

  @Provides
  @IntoSet
  fun onboardingDefinitionNavEntryProvider(
    navigator: Navigator,
  ): NavEntryProvider<*> = NavEntryProvider<Destination.OnboardingDefinition> { key ->
    NavEntry(key) {
      OnboardingDefinition(onNext = { navigator.goTo(Destination.OnboardingWelcome) })
    }
  }

  @Provides
  @IntoSet
  fun onboardingWelcomeNavEntryProvider(): NavEntryProvider<*> = NavEntryProvider<Destination.OnboardingWelcome> { key ->
    NavEntry(key) {
      OnboardingWelcome()
    }
  }
}
