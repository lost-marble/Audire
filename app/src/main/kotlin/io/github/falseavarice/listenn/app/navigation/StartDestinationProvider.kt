package io.github.falseavarice.listenn.app.navigation

import android.content.Intent
import androidx.datastore.core.DataStore
import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.app.MainActivity
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.folders.AudiobookFolders
import io.github.falseavarice.listenn.core.data.store.CurrentBookStore
import io.github.falseavarice.listenn.core.data.store.OnboardingCompletedStore
import io.github.falseavarice.listenn.core.data.store.OpenLastBookOnStartupStore
import io.github.falseavarice.listenn.core.featureflag.FeatureFlagFactory
import io.github.falseavarice.listenn.core.playback.PlayerController
import io.github.falseavarice.listenn.navigation.Destination
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

@Inject
class StartDestinationProvider(
  @OnboardingCompletedStore
  private val onboardingCompletedStore: DataStore<Boolean>,
  private val audiobookFolders: AudiobookFolders,
  @CurrentBookStore
  private val currentBookStore: DataStore<BookId?>,
  @OpenLastBookOnStartupStore
  private val openLastBookOnStartupStore: DataStore<Boolean>,
  private val playerController: PlayerController,
  private val featureFlags: FeatureFlagFactory,
) {

  suspend operator fun invoke(intent: Intent): List<Destination.Compose> {
    val (showOnboarding, openLastBookOnStartup, currentBookId) = withContext(Dispatchers.IO) {
      val onboardingDeferred = async { showOnboarding() }
      val openLastBookDeferred = async { openLastBookOnStartupStore.data.first() }
      val currentBookDeferred = async { currentBookStore.data.first() }
      // Load stored overrides alongside startup preferences before screens remember their flags.
      featureFlags.awaitOverrides()
      Triple(
        onboardingDeferred.await(),
        openLastBookDeferred.await(),
        currentBookDeferred.await(),
      )
    }

    if (showOnboarding) {
      return listOf(Destination.OnboardingWelcome)
    }

    val goToBook = intent.getBooleanExtra(MainActivity.Companion.NI_GO_TO_BOOK, false)
    if (goToBook || (openLastBookOnStartup && intent.action == Intent.ACTION_MAIN)) {
      if (currentBookId != null) {
        return listOf(Destination.BookOverview, Destination.Playback(currentBookId))
      }
    }

    if (intent.action == "playCurrent") {
      if (currentBookId != null) {
        playerController.play()
        return listOf(Destination.BookOverview, Destination.Playback(currentBookId))
      }
    }
    return listOf(Destination.BookOverview)
  }

  private suspend fun showOnboarding(): Boolean {
    return when {
      onboardingCompletedStore.data.first() -> false
      audiobookFolders.hasAnyFolders() -> false
      else -> true
    }
  }
}
