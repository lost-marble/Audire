package io.github.falseavarice.listenn.features.onboarding.welcome

import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.Navigator
import io.github.falseavarice.listenn.navigation.Origin

@Inject
class OnboardingWelcomeViewModel(private val navigator: Navigator) {

  fun next() {
    navigator.goTo(Destination.AddContent(origin = Origin.Onboarding))
  }
}
