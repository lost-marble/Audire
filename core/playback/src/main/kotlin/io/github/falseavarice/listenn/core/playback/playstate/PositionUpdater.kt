package io.github.falseavarice.listenn.core.playback.playstate

import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.repo.BookContentRepo
import io.github.falseavarice.listenn.core.data.repo.BookRepository
import io.github.falseavarice.listenn.core.data.repo.ListeningStatisticRepository
import io.github.falseavarice.listenn.core.logging.api.Logger
import io.github.falseavarice.listenn.core.playback.di.PlaybackScope
import io.github.falseavarice.listenn.core.playback.session.MediaId
import io.github.falseavarice.listenn.core.playback.session.bookId
import io.github.falseavarice.listenn.core.playback.session.positionInChapter
import io.github.falseavarice.listenn.core.playback.session.realChapterId
import io.github.falseavarice.listenn.core.playback.session.toMediaIdOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.seconds

@Inject
@SingleIn(PlaybackScope::class)
class PositionUpdater(
  private val bookRepo: BookRepository,
  private val contentRepo: BookContentRepo,
  private val listeningStatisticRepo: ListeningStatisticRepository,
  private val scope: CoroutineScope,
  private val playStateManager: PlayStateManager,
) : Player.Listener {

  private var player: Player? = null
  private var updateJob: Job? = null
  private var chapterWatch: Job? = null
  private val pendingWrites = ConcurrentHashMap<BookId, Any>()
  private val finalSaveScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  fun attachTo(player: Player) {
    this.player?.removeListener(this)
    this.player = player
    player.addListener(this)
    watchChapter(player.currentMediaItem)
    updateListeningBook()

    updateJob?.cancel()
    updateJob = scope.launch {
      playStateManager.playStateFlow
        .map { it == PlayStateManager.PlayState.Playing }
        .distinctUntilChanged()
        .collectLatest { playing ->
          if (playing) {
            while (true) {
              delay(15.seconds)
              flushPositionNow()
            }
          } else {
            flushPositionNow()
          }
        }
    }
  }

  override fun onEvents(
    player: Player,
    events: Player.Events,
  ) {
    if (events.containsAny(
        Player.EVENT_IS_PLAYING_CHANGED,
        Player.EVENT_PLAY_WHEN_READY_CHANGED,
        Player.EVENT_PLAYBACK_STATE_CHANGED,
        Player.EVENT_MEDIA_ITEM_TRANSITION,
      )
    ) {
      updateListeningBook()
    }
  }

  private fun updateListeningBook() {
    val current = player ?: return
    val bookId = if (current.isPlaying) current.currentMediaItem?.mediaId?.toMediaIdOrNull()?.bookId else null
    // Buffering should suspend the listening clock without triggering a folder export.
    val stopped = !current.playWhenReady || current.playbackState == Player.STATE_ENDED || current.playbackState == Player.STATE_IDLE
    listeningStatisticRepo.onPlaybackChanged(bookId, stopped)
  }

  override fun onPositionDiscontinuity(
    oldPosition: Player.PositionInfo,
    newPosition: Player.PositionInfo,
    reason: Int,
  ) {
    val previous = oldPosition.mediaItem?.mediaId?.toMediaIdOrNull()
    val next = newPosition.mediaItem?.mediaId?.toMediaIdOrNull()
    if (previous != null && next != null && previous.bookId != next.bookId && oldPosition.positionMs > 0L) {
      // A book switch can arrive between the periodic save and the next pause callback.
      scope.launch { savePosition(previous, oldPosition.positionMs) }
    }
    val intentional = reason == Player.DISCONTINUITY_REASON_SEEK || reason == Player.DISCONTINUITY_REASON_AUTO_TRANSITION
    if (intentional && next != null && newPosition.positionMs >= 0L) {
      // A seek or automatic transition can legitimately land exactly at the start of a chapter.
      scope.launch { savePosition(next, newPosition.positionMs) }
    } else {
      flushPosition()
    }
  }

  override fun onPlayWhenReadyChanged(
    playWhenReady: Boolean,
    reason: Int,
  ) {
    flushPosition()
  }

  override fun onPlaybackStateChanged(playbackState: Int) {
    if (playbackState == Player.STATE_IDLE || playbackState == Player.STATE_ENDED) {
      flushPosition()
    }
  }

  override fun onMediaItemTransition(
    mediaItem: MediaItem?,
    reason: Int,
  ) {
    watchChapter(mediaItem)
    flushPosition()
  }

  private fun watchChapter(item: MediaItem?) {
    chapterWatch?.cancel()
    val player = player ?: return
    val watchedId = item?.mediaId ?: return
    val mediaId = watchedId.toMediaIdOrNull() ?: return
    val bookId = mediaId.bookId ?: return
    val chapterId = mediaId.realChapterId ?: return
    chapterWatch = scope.launch {
      // Let Media3 finish the transition before changing its timeline.
      yield()
      contentRepo.flow(bookId).collect { content ->
        if (content != null && content.isActive && chapterId in content.chapters) return@collect
        if (player.currentMediaItem?.mediaId != watchedId) return@collect

        // Stop before clearing so losing a file does not signal end-of-book and advance the queue.
        player.pause()
        player.stop()
        player.clearMediaItems()
      }
    }
  }

  internal fun discardPendingPosition(bookId: BookId) {
    pendingWrites.remove(bookId)
  }

  private fun flushPosition() {
    scope.launch {
      flushPositionNow()
    }
  }

  suspend fun flushPositionNow() {
    val player = player ?: return
    val mediaItem = player.currentMediaItem ?: return
    // Loading, stopping or losing access to a source can briefly report zero, even for a resumed book.
    val currentPosition = player.currentPosition.takeIf { it > 0L } ?: return
    val mediaId = mediaItem.mediaId.toMediaIdOrNull() ?: return
    savePosition(mediaId, currentPosition)
  }

  private suspend fun savePosition(
    mediaId: MediaId,
    currentPosition: Long,
  ) {
    val bookId = mediaId.bookId ?: return
    val chapterId = mediaId.realChapterId ?: return
    val positionInChapter = mediaId.positionInChapter(currentPosition) ?: return
    val token = Any()
    pendingWrites[bookId] = token
    try {
      bookRepo.updateBook(bookId) { content ->
        // This transform runs under the repository writer lock, possibly after a seek or manual reset.
        if (pendingWrites[bookId] !== token) return@updateBook content
        when {
          chapterId == content.currentChapter && positionInChapter == content.positionInChapter -> content
          chapterId == content.missingChapter && positionInChapter == content.missingPositionMs -> content
          chapterId in content.chapters -> content.copy(
            currentChapter = chapterId,
            positionInChapter = positionInChapter,
            lastPlayedAt = Instant.now(),
          )
          chapterId == content.missingChapter -> content.copy(
            missingPositionMs = positionInChapter,
            lastPlayedAt = Instant.now(),
          )
          else -> {
            Logger.w("$mediaId not in $content")
            content
          }
        }
      }
    } finally {
      pendingWrites.remove(bookId, token)
    }
  }

  fun release() {
    // Snapshot Media3 on the main thread before release. The Room save must outlive the service job.
    val current = player
    val mediaId = current?.currentMediaItem?.mediaId?.toMediaIdOrNull()
    val position = current?.currentPosition ?: 0L
    if (mediaId != null && position > 0L) {
      finalSaveScope.launch { savePosition(mediaId, position) }
    }
    listeningStatisticRepo.onPlaybackChanged(null, stopped = true)
    player?.removeListener(this)
    chapterWatch?.cancel()
    updateJob?.cancel()
    player = null
  }
}
