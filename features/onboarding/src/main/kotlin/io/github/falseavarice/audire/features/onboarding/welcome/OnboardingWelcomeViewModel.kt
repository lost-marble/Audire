package io.github.falseavarice.audire.features.onboarding.welcome

import dev.zacsweers.metro.Inject
import io.github.falseavarice.audire.navigation.Destination
import io.github.falseavarice.audire.navigation.Navigator
import io.github.falseavarice.audire.navigation.Origin

@Inject
class OnboardingWelcomeViewModel(private val navigator: Navigator) {

  fun back() {
    navigator.goBack()
  }

  fun next() {
    navigator.goTo(Destination.AddContent(origin = Origin.Onboarding))
  }
}
