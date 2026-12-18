package io.github.falseavarice.listenn.core.playback.player

import androidx.datastore.core.DataStore
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.analytics.api.Analytics
import io.github.falseavarice.listenn.core.common.DispatcherProvider
import io.github.falseavarice.listenn.core.data.BookContent
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.EqualizerSetting
import io.github.falseavarice.listenn.core.data.repo.BookRepository
import io.github.falseavarice.listenn.core.data.store.AutoRewindAmountStore
import io.github.falseavarice.listenn.core.data.store.CurrentBookStore
import io.github.falseavarice.listenn.core.data.store.FastForwardTimeStore
import io.github.falseavarice.listenn.core.data.store.RewindTimeStore
import io.github.falseavarice.listenn.core.logging.api.Logger
import io.github.falseavarice.listenn.core.playback.audio.EqualizerAudioProcessor
import io.github.falseavarice.listenn.core.playback.di.PlaybackScope
import io.github.falseavarice.listenn.core.playback.misc.Decibel
import io.github.falseavarice.listenn.core.playback.misc.VolumeGain
import io.github.falseavarice.listenn.core.playback.session.CustomCommand
import io.github.falseavarice.listenn.core.playback.session.MediaItemProvider
import io.github.falseavarice.listenn.core.playback.session.bookId
import io.github.falseavarice.listenn.core.playback.session.playbackItemForPosition
import io.github.falseavarice.listenn.core.playback.session.positionInMediaItem
import io.github.falseavarice.listenn.core.playback.session.toMediaIdOrNull
import io.github.falseavarice.listenn.core.sleeptimer.SleepTimer
import io.github.falseavarice.listenn.core.sleeptimer.SleepTimerState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import kotlin.time.Duration.Companion.seconds

@Inject
@SingleIn(PlaybackScope::class)
class ListennPlayer(
  private val player: Player,
  private val repo: BookRepository,
  @CurrentBookStore
  private val currentBookStoreId: DataStore<BookId?>,
  @RewindTimeStore
  private val rewindTimeStore: DataStore<Int>,
  @FastForwardTimeStore
  private val fastForwardTimeStore: DataStore<Int>,
  @AutoRewindAmountStore
  private val autoRewindAmountStore: DataStore<Int>,
  private val mediaItemProvider: MediaItemProvider,
  private val scope: CoroutineScope,
  private val volumeGain: VolumeGain,
  private val equalizerAudioProcessor: EqualizerAudioProcessor,
  private val sleepTimer: SleepTimer,
  private val analytics: Analytics,
  private val queue: PlaybackQueue,
  private val dispatchers: DispatcherProvider,
) : ForwardingPlayer(player) {

  private data class QueuedBook(val previous: BookId, val target: BookId)

  private var request = 0L
  private var pendingQueue: QueuedBook? = null
  private val loadedId: BookId?
    get() = player.currentMediaItem?.mediaId?.toMediaIdOrNull()?.bookId

  private var pausedAtWallTimeMs: Long = 0L
  private var setBookJob: Job? = null
  private var loadingBookId: BookId? = null
  internal var currentTimeMsProvider: () -> Long = { System.currentTimeMillis() }

  private val playbackListener = object : Player.Listener {
    override fun onPositionDiscontinuity(
      oldPosition: Player.PositionInfo,
      newPosition: Player.PositionInfo,
      reason: Int,
    ) {
      if (reason == DISCONTINUITY_REASON_AUTO_TRANSITION) {
        pauseAndDisableSleepTimerIfEndOfChapter()
      }
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
      if (playbackState != STATE_ENDED) return
      if (sleepTimer.state.value is SleepTimerState.Enabled.WithEndOfChapter) {
        pauseAndDisableSleepTimerIfEndOfChapter()
        return
      }
      val finished = loadedId ?: return
      if (!player.playWhenReady || pendingQueue != null || loadingBookId != null) return
      val generation = request
      setBookJob = scope.launch {
        try {
          val next = queue.nextAfter(finished) ?: return@launch
          if (generation != request || !stillEnded(finished)) return@launch
          load(CustomCommand.PrepareBook(next, play = true, fromQueue = true), generation, finished)
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Logger.w(e, "Could not advance the playback queue")
        }
      }
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
      if (!isPlaying) return
      confirmQueuedPlayback()
    }

    override fun onPlayerError(error: PlaybackException) {
      pendingQueue = null
    }

    override fun onPlayWhenReadyChanged(
      playWhenReady: Boolean,
      reason: Int,
    ) {
      Logger.d("onPlayWhenReadyChanged: playWhenReady=$playWhenReady, reason=$reason")
      if (!playWhenReady) {
        pausedAtWallTimeMs = currentTimeMsProvider()
      } else {
        performAutoRewind()
      }
    }

    private fun pauseAndDisableSleepTimerIfEndOfChapter() {
      if (sleepTimer.state.value !is SleepTimerState.Enabled.WithEndOfChapter) return
      Logger.v("Pausing due to EndOfChapter")
      sleepTimer.disable()
      player.pause()
    }
  }

  init {
    player.addListener(playbackListener)
  }

  fun forceSeekToNext() {
    pausedAtWallTimeMs = 0L
    scope.launch {
      val nextMediaItemIndex = player.nextMediaItemIndex.takeUnless { it == C.INDEX_UNSET }
        ?: return@launch
      player.seekTo(nextMediaItemIndex, 0)
    }
  }

  fun forceSeekToPrevious() {
    pausedAtWallTimeMs = 0L
    scope.launch {
      val currentPosition = player.currentPosition
      if (currentPosition > THRESHOLD_FOR_BACK_SEEK_MS) {
        player.seekTo(0)
      } else {
        val previousMediaItemIndex = player.previousMediaItemIndex.takeUnless { it == C.INDEX_UNSET }
        if (previousMediaItemIndex != null) {
          player.seekTo(previousMediaItemIndex, 0)
        } else {
          player.seekTo(0)
        }
      }
    }
  }

  override fun getAvailableCommands(): Player.Commands {
    // On Android 13, the notification always shows the "skip to next" and "skip to previous"
    // actions.
    // However these are also used internally when seeking for example through a bluetooth headset
    // We use these and delegate them to fast forward / rewind.
    // The player however only advertises the seek to next and previous item in the case
    // that it's not the first or last track. Therefore we manually advertise that these
    // are available.
    return super.getAvailableCommands()
      .buildUpon()
      .addAll(
        COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM,
        COMMAND_SEEK_TO_PREVIOUS,
        COMMAND_SEEK_TO_NEXT,
        COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
      )
      .build()
  }

  override fun seekToPreviousMediaItem() {
    seekBack()
  }

  override fun seekToNextMediaItem() {
    seekForward()
  }

  override fun seekToPrevious() {
    seekBack()
  }

  override fun seekToNext() {
    seekForward()
  }

  override fun seekBack() = skip(rewindTimeStore, -1)

  override fun seekForward() = skip(fastForwardTimeStore, 1)

  private fun skip(store: DataStore<Int>, direction: Int) {
    pausedAtWallTimeMs = 0L
    val generation = request
    val bookId = loadedId ?: return
    scope.launch {
      val delta = store.data.first().seconds.inWholeMilliseconds * direction
      if (generation != request || loadedId != bookId) return@launch
      val index = player.currentMediaItemIndex
      val target = seekTarget(index, player.currentPosition, delta, player.mediaItemCount) { item ->
        // The metadata duration describes the clipped mark, even before ExoPlayer buffers it.
        player.getMediaItemAt(item).mediaMetadata.durationMs?.takeIf { it >= 0 }
          ?: player.duration.takeIf { item == index && it >= 0 }
      } ?: return@launch
      player.seekTo(target.index, target.positionMs)
    }
  }

  override fun play() {
    playWhenReady = true
  }

  override fun setPlayWhenReady(playWhenReady: Boolean) {
    Logger.d("setPlayWhenReady=$playWhenReady")
    analytics.event(if (playWhenReady) "play" else "pause")

    if (playWhenReady) {
      if (!player.playWhenReady) updateLastPlayedAt()
      performAutoRewind()
    } else {
      pausedAtWallTimeMs = currentTimeMsProvider()
    }
    super.setPlayWhenReady(playWhenReady)
  }

  private fun performAutoRewind() {
    val pausedAt = pausedAtWallTimeMs
    pausedAtWallTimeMs = 0L
    if (pausedAt <= 0L) return
    val pauseDurationMs = currentTimeMsProvider() - pausedAt
    Logger.d("performAutoRewind: pauseDurationMs=$pauseDurationMs, threshold=$AUTO_REWIND_THRESHOLD_MS")
    if (pauseDurationMs >= AUTO_REWIND_THRESHOLD_MS) {
      val generation = request
      val bookId = loadedId ?: return
      scope.launch {
        val autoRewindSec = autoRewindAmountStore.data.first()
        Logger.d("performAutoRewind: rewinding by $autoRewindSec seconds")
        if (autoRewindSec > 0 && generation == request && loadedId == bookId && player.currentPosition >= 0) {
          player.seekTo((player.currentPosition - autoRewindSec.seconds.inWholeMilliseconds).coerceAtLeast(0L))
        }
      }
    }
  }

  override fun pause() {
    playWhenReady = false
  }

  private fun updateLastPlayedAt() {
    val bookId = loadedId ?: return
    scope.launch {
      repo.updateBook(bookId) { it.copy(lastPlayedAt = Instant.now()) }
    }
  }

  override fun getPlaybackState(): Int = when (val state = super.getPlaybackState()) {
    // redirect buffering to ready to prevent visual artifacts on seeking
    STATE_BUFFERING -> STATE_READY
    else -> state
  }

  override fun setMediaItem(
    mediaItem: MediaItem,
    startPositionMs: Long,
  ) {
    setBook(mediaItem)
  }

  override fun setMediaItem(
    mediaItem: MediaItem,
    resetPosition: Boolean,
  ) {
    setBook(mediaItem)
  }

  override fun setMediaItems(mediaItems: List<MediaItem>) {
    val first = mediaItems.firstOrNull() ?: return
    setBook(first)
  }

  override fun setMediaItems(
    mediaItems: List<MediaItem>,
    resetPosition: Boolean,
  ) {
    val first = mediaItems.firstOrNull() ?: return
    setBook(first)
  }

  override fun setMediaItem(mediaItem: MediaItem) {
    setBook(mediaItem)
  }

  override fun setMediaItems(
    mediaItems: List<MediaItem>,
    startIndex: Int,
    startPositionMs: Long,
  ) {
    val first = mediaItems.firstOrNull() ?: return
    setBook(first)
  }

  @IgnorableReturnValue
  private fun beginRequest(): Long {
    setBookJob?.cancel()
    setBookJob = null
    loadingBookId = null
    return ++request
  }

  internal fun unloadForProgressChange(bookId: BookId) {
    if (loadingBookId != bookId && loadedId != bookId) return
    beginRequest()
    if (loadedId != bookId) return
    pendingQueue = null
    player.pause()
    player.stop()
    player.clearMediaItems()
    pausedAtWallTimeMs = 0L
  }

  private fun setBook(mediaItem: MediaItem) {
    val id = mediaItem.mediaId.toMediaIdOrNull()?.bookId ?: return
    val generation = beginRequest()
    if (loadedId == id && player.playbackState != STATE_IDLE) return
    // External controllers can send play() immediately after setMediaItem().
    // Retire the old timeline first so that command cannot resume the wrong book.
    pendingQueue = null
    val resume = player.playWhenReady
    if (resume) player.pause()
    player.clearMediaItems()
    if (resume) player.play()
    setBookJob = scope.launch {
      try {
        load(CustomCommand.PrepareBook(id), generation)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Logger.w(e, "Could not load media item")
      }
    }
  }

  internal suspend fun prepareCurrentBookIfIdle() {
    val generation = request
    val current = currentBookStoreId.data.first() ?: return
    if (generation != request || player.playbackState != STATE_IDLE || loadingBookId != null) return
    load(CustomCommand.PrepareBook(current), beginRequest())
  }

  internal suspend fun prepareBook(command: CustomCommand.PrepareBook): Boolean {
    val generation = beginRequest()
    return load(command, generation)
  }

  private fun stillEnded(id: BookId): Boolean =
    loadedId == id && player.playbackState == STATE_ENDED && player.playWhenReady

  @IgnorableReturnValue
  private suspend fun load(
    command: CustomCommand.PrepareBook,
    generation: Long,
    finished: BookId? = null,
  ): Boolean {
    val id = command.bookId
    val sameBook = loadedId == id && player.playbackState != STATE_IDLE
    if (sameBook && command.chapterId == null && !command.fromQueue) {
      if (command.play) play()
      return true
    }

    loadingBookId = id
    try {
      val book = repo.get(id)?.takeIf { it.content.isActive } ?: return false
      val position = if (command.chapterId != null) command.positionMs else book.content.positionInChapter
      val chapter = command.chapterId ?: book.content.currentChapter
      val item = withContext(dispatchers.io) {
        book.playbackItemForPosition(chapter, position)
      } ?: return false
      if (generation != request) return false
      val offset = item.positionInMediaItem(position)
      val reuse = sameBook && !command.fromQueue && item.index < player.mediaItemCount &&
        player.getMediaItemAt(item.index).mediaId.toMediaIdOrNull() == item.mediaId
      val mediaItems = if (reuse) null else withContext(dispatchers.io) {
        mediaItemProvider.playbackItems(book)
      }
      currentCoroutineContext().ensureActive()
      if (generation != request) return false
      val previous = currentBookStoreId.data.first()
      if (finished != null && queue.nextAfter(finished) != id) return false
      if (generation != request || (finished != null && !stillEnded(finished))) return false
      val queued = if (command.fromQueue) {
        QueuedBook(previous ?: return false, id)
      } else {
        if (previous != id) {
          currentBookStoreId.updateData { id }
          if (generation != request) return false
        }
        null
      }
      // A rescan can retire the timeline while the store write suspends.
      if (reuse && (loadedId != id || item.index >= player.mediaItemCount)) return false
      if (loadedId != null && loadedId != id && !command.play) player.pause()
      pausedAtWallTimeMs = 0L
      pendingQueue = queued
      if (mediaItems == null) {
        player.seekTo(item.index, offset)
      } else {
        player.setPlaybackSpeed(book.content.playbackSpeed)
        if (player is ExoPlayer) player.skipSilenceEnabled = book.content.skipSilence
        volumeGain.gain = Decibel(book.content.gain)
        equalizerAudioProcessor.setSetting(book.content.equalizerSetting)
        player.setMediaItems(mediaItems, item.index, offset)
        player.prepare()
      }
      if (command.play) {
        play()
        confirmQueuedPlayback()
      }
      return true
    } finally {
      if (request == generation) loadingBookId = null
    }
  }

  private fun confirmQueuedPlayback() {
    val queued = pendingQueue ?: return
    if (!player.isPlaying || loadedId != queued.target) return
    pendingQueue = null
    scope.launch {
      try {
        queue.started(queued.previous, queued.target)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Logger.w(e, "Could not save queue advancement")
      }
    }
  }

  override fun setPlaybackSpeed(speed: Float) {
    super.setPlaybackSpeed(speed)
    scope.launch {
      updateBook { it.copy(playbackSpeed = speed) }
    }
  }

  fun setSkipSilenceEnabled(enabled: Boolean) {
    scope.launch {
      updateBook { it.copy(skipSilence = enabled) }
    }
    if (player is ExoPlayer) {
      player.skipSilenceEnabled = enabled
    }
  }

  fun setGain(gain: Decibel) {
    volumeGain.gain = gain
    scope.launch {
      updateBook { it.copy(gain = gain.value) }
    }
  }

  fun setEqualizer(bands: List<Int>) {
    val setting = EqualizerSetting(bands)
    val wasFlat = equalizerAudioProcessor.getSetting().isFlat
    equalizerAudioProcessor.setSetting(setting)
    if (wasFlat != setting.isFlat && player.playbackState != Player.STATE_IDLE) {
      player.seekTo(player.currentPosition)
    }
    scope.launch {
      updateBook { it.copy(equalizer = setting.serialize()) }
    }
  }

  private suspend fun updateBook(update: (BookContent) -> BookContent) {
    val bookId = loadedId ?: return
    repo.updateBook(bookId, update)
  }
}

private const val THRESHOLD_FOR_BACK_SEEK_MS = 2000
internal const val AUTO_REWIND_THRESHOLD_MS = 10_000L
