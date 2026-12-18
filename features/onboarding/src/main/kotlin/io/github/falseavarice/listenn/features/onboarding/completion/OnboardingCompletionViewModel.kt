package io.github.falseavarice.listenn.features.onboarding.completion

import androidx.datastore.core.DataStore
import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.core.data.store.OnboardingCompletedStore
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.Navigator
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

@Inject
class OnboardingCompletionViewModel(
  @OnboardingCompletedStore
  private val onboardingCompletedStore: DataStore<Boolean>,
  private val navigator: Navigator,
) {

  private val scope = MainScope()

  fun next() {
    scope.launch {
      onboardingCompletedStore.updateData { true }
    }
    navigator.setRoot(Destination.BookOverview)
  }

  fun back() {
    navigator.goBack()
  }
}
