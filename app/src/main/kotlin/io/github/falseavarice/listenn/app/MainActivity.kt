package io.github.falseavarice.listenn.app

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.datastore.core.DataStore
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.app.navigation.BottomSheetSceneStrategy
import io.github.falseavarice.listenn.app.navigation.NavEntryResolver
import io.github.falseavarice.listenn.app.navigation.StartDestinationProvider
import io.github.falseavarice.listenn.core.analytics.api.Analytics
import io.github.falseavarice.listenn.core.common.rootGraphAs
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.ThemeColor
import io.github.falseavarice.listenn.core.data.ThemeMode
import io.github.falseavarice.listenn.core.data.repo.BookContentRepo
import io.github.falseavarice.listenn.core.data.repo.ListeningStatisticRepository
import io.github.falseavarice.listenn.core.data.store.CurrentBookStore
import io.github.falseavarice.listenn.core.data.store.ThemeColorStore
import io.github.falseavarice.listenn.core.data.store.ThemeModeStore
import io.github.falseavarice.listenn.core.logging.api.Logger
import io.github.falseavarice.listenn.core.playback.playstate.PlayStateManager
import io.github.falseavarice.listenn.core.scanner.MediaScanTrigger
import io.github.falseavarice.listenn.core.ui.ListennTheme
import io.github.falseavarice.listenn.core.ui.LocalAppReady
import io.github.falseavarice.listenn.core.ui.LocalSharedTransitionScope
import io.github.falseavarice.listenn.core.ui.rememberCoverPalette
import io.github.falseavarice.listenn.core.ui.usesDarkGlass
import io.github.falseavarice.listenn.features.review.ReviewFeature
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.NavigationCommand
import io.github.falseavarice.listenn.navigation.Navigator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@ContributesTo(AppScope::class)
interface MainActivityGraph {
  fun inject(activity: MainActivity)
}

class MainActivity : AppCompatActivity() {

  @Inject
  private lateinit var navigator: Navigator

  @Inject
  lateinit var navEntryResolver: NavEntryResolver

  @Inject
  private lateinit var startDestinationProvider: StartDestinationProvider

  @Inject
  private lateinit var analytics: Analytics

  @Inject
  @ThemeModeStore
  private lateinit var themeModeStore: DataStore<ThemeMode>

  @Inject
  @ThemeColorStore
  private lateinit var themeColorStore: DataStore<ThemeColor>

  @Inject
  @CurrentBookStore
  private lateinit var currentBookStore: DataStore<BookId?>

  @Inject
  private lateinit var bookContentRepo: BookContentRepo

  @Inject
  private lateinit var mediaScanTrigger: MediaScanTrigger

  @Inject
  private lateinit var statistics: ListeningStatisticRepository

  @Inject
  private lateinit var playStateManager: PlayStateManager

  private var isAppReady = false

  @OptIn(ExperimentalSharedTransitionApi::class, ExperimentalCoroutinesApi::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    rootGraphAs<MainActivityGraph>().inject(this)
    super.onCreate(savedInstanceState)

    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
    )
    if (android.os.Build.VERSION.SDK_INT >= 29) {
      window.isNavigationBarContrastEnforced = false
    }

    val content: android.view.View = findViewById(android.R.id.content)
    val splashStartTime = android.os.SystemClock.uptimeMillis()
    val minSplashDuration = 100L
    val maxSplashDuration = 1500L
    content.viewTreeObserver.addOnPreDrawListener(
      object : android.view.ViewTreeObserver.OnPreDrawListener {
        override fun onPreDraw(): Boolean {
          val elapsed = android.os.SystemClock.uptimeMillis() - splashStartTime
          return if ((isAppReady && elapsed >= minSplashDuration) || elapsed >= maxSplashDuration) {
            content.viewTreeObserver.removeOnPreDrawListener(this)
            true
          } else {
            false
          }
        }
      },
    )

    setContent {
      val startDestinations = produceState<Array<Destination.Compose>?>(null, intent) {
        value = startDestinationProvider(intent).toTypedArray()
      }.value ?: return@setContent

      @Suppress("UNCHECKED_CAST")
      val backStack = rememberNavBackStack(*startDestinations) as MutableList<Destination.Compose>
      LaunchedEffect(playStateManager) {
        playStateManager.queueTransitions.collect { transition ->
          // A bookmark sheet or another screen may be above the player. Leave it in place.
          val index = backStack.indexOfLast { it == Destination.Playback(transition.previous) }
          if (index >= 0) backStack[index] = Destination.Playback(transition.target)
        }
      }
      LaunchedEffect(backStack.last()) {
        analytics.screenView(backStack.last().trackingName)
      }
      val themeMode = themeModeStore.data.collectAsState(initial = null).value
        ?: return@setContent
      val themeColor = themeColorStore.data.collectAsState(initial = null).value
        ?: return@setContent
      val isDarkTheme = usesDarkGlass(themeMode, themeColor)
      val currentCoverFlow = remember {
        currentBookStore.data.flatMapLatest { bookId ->
          if (bookId == null) {
            flowOf(null)
          } else {
            bookContentRepo.flow(bookId).map { book -> book?.takeIf { it.isActive }?.coverUrl }
          }
        }.distinctUntilChanged()
      }
      val currentCover = currentCoverFlow.collectAsState(initial = null).value

      DisposableEffect(isDarkTheme) {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.isAppearanceLightStatusBars = !isDarkTheme
        insetsController.isAppearanceLightNavigationBars = !isDarkTheme
        enableEdgeToEdge(
          statusBarStyle = if (isDarkTheme) {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
          } else {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
          },
          navigationBarStyle = if (isDarkTheme) {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
          } else {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
          },
        )
        if (android.os.Build.VERSION.SDK_INT >= 29) {
          window.isNavigationBarContrastEnforced = false
        }
        onDispose {}
      }

      ListennTheme(
        themeMode = themeMode,
        themeColor = themeColor,
        backdropPalette = rememberCoverPalette(currentCover),
      ) {
        val bottomSheetStrategy = remember { BottomSheetSceneStrategy<Destination.Compose>() }
        val dialogStrategy = remember { DialogSceneStrategy<Destination.Compose>() }

        SharedTransitionLayout {
          CompositionLocalProvider(
            LocalSharedTransitionScope provides this,
            LocalAppReady provides { isAppReady = true },
          ) {
            NavDisplay(
              backStack = backStack,
              sceneStrategies = listOf(bottomSheetStrategy, dialogStrategy),
              transitionSpec = {
                if (isBookOverviewPlaybackTransition(initialState.destination(), targetState.destination())) {
                  BookOverviewPlaybackEnterTransition togetherWith BookOverviewPlaybackExitTransition
                } else {
                  PageEnterTransition togetherWith PageExitTransition
                }
              },
              popTransitionSpec = {
                if (isBookOverviewPlaybackTransition(initialState.destination(), targetState.destination())) {
                  BookOverviewPlaybackEnterTransition togetherWith BookOverviewPlaybackExitTransition
                } else {
                  PageEnterTransition togetherWith PageExitTransition
                }
              },
              predictivePopTransitionSpec = {
                if (isBookOverviewPlaybackTransition(initialState.destination(), targetState.destination())) {
                  BookOverviewPlaybackEnterTransition togetherWith BookOverviewPlaybackExitTransition
                } else {
                  PageEnterTransition togetherWith PageExitTransition
                }
              },

              onBack = {
                if (backStack.size > 1) {
                  backStack.removeLastOrNull()
                }
              },
              entryProvider = { key ->
                navEntryResolver.create(key)
              },
            )
          }
        }

        LaunchedEffect(navigator) {
          navigator.navigationCommands.collect { command ->
            when (command) {
              is NavigationCommand.GoTo -> {
                when (val destination = command.destination) {
                  is Destination.Compose -> {
                    backStack += destination
                  }
                  is Destination.Activity -> {
                    startActivity(destination.intent)
                  }
                  Destination.BatteryOptimization -> {
                    toBatteryOptimizations()
                  }
                  is Destination.Website -> {
                    try {
                      startActivity(Intent(Intent.ACTION_VIEW, destination.url.toUri()))
                    } catch (exception: ActivityNotFoundException) {
                      Logger.w(exception)
                    }
                  }
                }
              }
              NavigationCommand.GoBack -> {
                if (backStack.size > 1) {
                  backStack.removeLastOrNull()
                }
              }
              NavigationCommand.MinimizeApp -> {
                moveTaskToBack(true)
              }
              is NavigationCommand.SetRoot -> {
                backStack.clear()
                backStack.add(command.root)
              }
              is NavigationCommand.Replace -> {
                if (backStack.isNotEmpty()) {
                  backStack[backStack.lastIndex] = command.destination
                } else {
                  backStack += command.destination
                }
              }
            }
          }
        }

        ReviewFeature()
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
  }

  override fun onStart() {
    super.onStart()
    statistics.onAppVisibilityChanged(true)
  }

  override fun onStop() {
    if (!isChangingConfigurations) statistics.onAppVisibilityChanged(false)
    super.onStop()
  }

  override fun onResume() {
    super.onResume()
    mediaScanTrigger.scan()
  }

  private fun toBatteryOptimizations() {
    val intent = Intent()
      .apply {
        @Suppress("BatteryLife")
        action = Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
        data = "package:$packageName".toUri()
      }
    try {
      startActivity(intent)
    } catch (e: ActivityNotFoundException) {
      Logger.w(e, "Can't request ignoring battery optimizations")
    }
  }

  companion object {

    const val NI_GO_TO_BOOK = "niGotoBook"

    fun goToBookIntent(context: Context) = Intent(context, MainActivity::class.java).apply {
      putExtra(NI_GO_TO_BOOK, true)
      flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
    }
  }
}
