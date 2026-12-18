package io.github.falseavarice.listenn.core.playback

import android.content.ComponentName
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionResult
import androidx.media3.session.SessionToken
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.ChapterId
import io.github.falseavarice.listenn.core.data.store.CurrentBookStore
import io.github.falseavarice.listenn.core.logging.api.Logger
import io.github.falseavarice.listenn.core.playback.misc.Decibel
import io.github.falseavarice.listenn.core.playback.session.CustomCommand
import io.github.falseavarice.listenn.core.playback.session.PlaybackService
import io.github.falseavarice.listenn.core.playback.session.bookId
import io.github.falseavarice.listenn.core.playback.session.sendCustomCommand
import io.github.falseavarice.listenn.core.playback.session.toMediaIdOrNull
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.guava.asDeferred
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@SingleIn(AppScope::class)
@Inject
class PlayerController(
  private val context: Context,
  @CurrentBookStore
  private val currentBookStoreId: DataStore<BookId?>,
) {

  private var _controller: Deferred<MediaController> = newControllerAsync()

  private fun newControllerAsync() = MediaController
    .Builder(context, SessionToken(context, ComponentName(context, PlaybackService::class.java)))
    .buildAsync()
    .asDeferred()

  private val controller: Deferred<MediaController>
    get() {
      if (_controller.isCompleted) {
        if (_controller.getCompletionExceptionOrNull() != null) {
          _controller = newControllerAsync()
        } else {
          val completedController = _controller.getCompleted()
          if (!completedController.isConnected) {
            completedController.release()
            _controller = newControllerAsync()
          }
        }
      }
      return _controller
    }
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private val commands = Mutex()

  fun setPosition(
    bookId: BookId,
    time: Long,
    id: ChapterId,
    play: Boolean = false,
  ) = prepare(CustomCommand.PrepareBook(bookId, id, time, play))

  fun selectBook(bookId: BookId) = prepare(CustomCommand.PrepareBook(bookId))

  fun playQueued(bookId: BookId) = prepare(CustomCommand.PrepareBook(bookId, play = true, fromQueue = true))

  private fun prepare(command: CustomCommand.PrepareBook) = execute { controller ->
    val result = controller.sendCustomCommand(command).await()
    if (result.resultCode != SessionResult.RESULT_SUCCESS) {
      Logger.w("Could not prepare requested book: ${result.resultCode}")
    }
  }

  suspend fun unloadForProgressChange(bookId: BookId) = commands.withLock {
    // Wait for the service to retire its old timeline before the library writes the new position.
    val controller = awaitConnect() ?: return@withLock
    try {
      val result = controller.sendCustomCommand(CustomCommand.UnloadForProgressChange(bookId)).await()
      if (result.resultCode != SessionResult.RESULT_SUCCESS) {
        Logger.w("Could not unload book before changing progress: ${result.resultCode}")
      }
    } catch (e: Exception) {
      if (e is CancellationException) currentCoroutineContext().ensureActive()
      Logger.w(e, "Playback service disconnected while changing progress")
    }
  }

  fun skipSilence(skip: Boolean) = executeAfterPrepare { controller ->
    controller.sendCustomCommand(CustomCommand.SetSkipSilence(skip))
  }

  fun fastForward() = executeAfterPrepare { controller ->
    controller.seekForward()
  }

  fun rewind() = executeAfterPrepare { controller ->
    controller.seekBack()
  }

  fun previous() = executeAfterPrepare { controller ->
    controller.sendCustomCommand(CustomCommand.ForceSeekToPrevious)
  }

  fun next() = executeAfterPrepare { controller ->
    controller.sendCustomCommand(CustomCommand.ForceSeekToNext)
  }

  fun play() = executeAfterPrepare { controller ->
    controller.play()
  }

  fun play(bookId: BookId) = prepare(CustomCommand.PrepareBook(bookId, play = true))

  fun playPause() = executeAfterPrepare { controller ->
    if (controller.playWhenReady) {
      controller.pause()
    } else {
      controller.play()
    }
  }

  private suspend fun maybePrepare(controller: MediaController): Boolean {
    val bookId = currentBookStoreId.data.first() ?: return false
    if (controller.currentBookId() == bookId &&
      controller.playbackState in listOf(Player.STATE_READY, Player.STATE_BUFFERING)
    ) {
      return true
    }
    val result = controller.sendCustomCommand(CustomCommand.PrepareBook(bookId)).await()
    return result.resultCode == SessionResult.RESULT_SUCCESS
  }

  private fun MediaController.currentBookId(): BookId? {
    val currentMediaItem = currentMediaItem ?: return null
    val mediaId = currentMediaItem.mediaId.toMediaIdOrNull() ?: return null
    return mediaId.bookId
  }

  fun pauseWithRewind(rewind: Duration) = executeAfterPrepare { controller ->
    controller.pause()
    val position = controller.currentPosition
    if (position >= 0) controller.seekTo((position - rewind.inWholeMilliseconds).coerceAtLeast(0L))
  }

  fun setSpeed(speed: Float) = executeAfterPrepare { controller ->
    controller.setPlaybackSpeed(speed)
  }

  fun setGain(gain: Decibel) = executeAfterPrepare { controller ->
    controller.sendCustomCommand(CustomCommand.SetGain(gain))
  }

  fun setEqualizer(bands: List<Int>) = executeAfterPrepare { controller ->
    controller.sendCustomCommand(CustomCommand.SetEqualizer(bands))
  }

  fun setVolume(volume: Float) = executeAfterPrepare {
    require(volume in 0F..1F)
    it.volume = volume
  }

  suspend fun livePlaybackState(bookId: BookId? = null): LivePlaybackState? {
    val controller = awaitConnect() ?: return null
    return controller.livePlaybackStateSnapshot(bookId)
  }

  fun livePlaybackStateFlow(bookId: BookId? = null): Flow<LivePlaybackState?> = callbackFlow {
    val controller = awaitConnect()
    if (controller == null) {
      trySend(null)
      close()
      return@callbackFlow
    }

    fun emitSnapshot() {
      trySend(controller.livePlaybackStateSnapshot(bookId))
    }

    var tickJob: Job? = null
    fun updateTicking() {
      val isPlaying = when {
        controller.playbackState == Player.STATE_ENDED || controller.playbackState == Player.STATE_IDLE -> false
        else -> controller.playWhenReady
      }
      if (!isPlaying) {
        tickJob?.cancel()
        return
      }
      if (tickJob?.isActive == true) {
        return
      }
      tickJob = launch {
        while (isActive) {
          delay(500.milliseconds)
          emitSnapshot()
        }
      }
    }

    val listener = object : Player.Listener {
      override fun onEvents(
        player: Player,
        events: Player.Events,
      ) {
        if (events.containsAny(
            Player.EVENT_PLAY_WHEN_READY_CHANGED,
            Player.EVENT_MEDIA_ITEM_TRANSITION,
            Player.EVENT_PLAYBACK_STATE_CHANGED,
          )
        ) {
          emitSnapshot()
          updateTicking()
        }
        if (events.containsAny(
            Player.EVENT_POSITION_DISCONTINUITY,
            Player.EVENT_PLAYBACK_PARAMETERS_CHANGED,
          )
        ) {
          emitSnapshot()
        }
      }
    }

    controller.addListener(listener)
    emitSnapshot()
    updateTicking()
    awaitClose {
      tickJob?.cancel()
      controller.removeListener(listener)
    }
  }

  fun playbackEndedFlow(): Flow<BookId> = callbackFlow {
    val controller = awaitConnect()
    if (controller == null) {
      close()
      return@callbackFlow
    }

    val listener = object : Player.Listener {
      override fun onPlaybackStateChanged(playbackState: Int) {
        if (playbackState == Player.STATE_ENDED) {
          launch {
            val bookId = controller.currentBookId() ?: currentBookStoreId.data.first()
            if (bookId != null) {
              trySend(bookId)
            }
          }
        }
      }
    }

    controller.addListener(listener)
    awaitClose {
      controller.removeListener(listener)
    }
  }

  private fun executeAfterPrepare(action: suspend (MediaController) -> Unit) = execute { controller ->
    if (maybePrepare(controller)) action(controller)
  }

  // Keep controller requests in tap order, including the initial service connection.
  private fun execute(action: suspend (MediaController) -> Unit) {
    scope.launch {
      commands.withLock {
        try {
          val controller = awaitConnect() ?: return@withLock
          action(controller)
        } catch (e: Exception) {
          if (e is CancellationException) currentCoroutineContext().ensureActive()
          Logger.w(e, "Playback command failed")
        }
      }
    }
  }

  @IgnorableReturnValue
  suspend fun awaitConnect(): MediaController? {
    return try {
      controller.await()
    } catch (e: Exception) {
      if (e is CancellationException) currentCoroutineContext().ensureActive()
      Logger.w(e, "Error while connecting to media controller")
      null
    }
  }
}
