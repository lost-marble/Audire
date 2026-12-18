package io.github.falseavarice.listenn.core.playback.session

import android.content.Intent
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.core.common.rootGraphAs
import io.github.falseavarice.listenn.core.data.repo.ListeningStatisticRepository
import io.github.falseavarice.listenn.core.playback.di.PlaybackGraph
import io.github.falseavarice.listenn.core.playback.player.ListennPlayer
import io.github.falseavarice.listenn.core.playback.playstate.PositionUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel

class PlaybackService : MediaLibraryService() {

  @Inject
  lateinit var session: MediaLibrarySession

  @Inject
  lateinit var scope: CoroutineScope

  @Inject
  lateinit var player: ListennPlayer

  @Inject
  lateinit var statistics: ListeningStatisticRepository

  @Inject
  lateinit var positionUpdater: PositionUpdater

  @Inject
  lateinit var listennNotificationProvider: ListennMediaNotificationProvider

  override fun onCreate() {
    super.onCreate()
    rootGraphAs<PlaybackGraph.Provider>()
      .playbackGraphFactory
      .create(this)
      .inject(this)
    setMediaNotificationProvider(listennNotificationProvider)
  }

  private fun release() {
    positionUpdater.release()
    player.release()
    session.release()
    scope.cancel()
  }

  override fun onTaskRemoved(rootIntent: Intent?) {
    statistics.onAppVisibilityChanged(false)
    super.onTaskRemoved(rootIntent)
  }

  override fun onDestroy() {
    release()
    super.onDestroy()
  }

  override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
    return session
  }
}
