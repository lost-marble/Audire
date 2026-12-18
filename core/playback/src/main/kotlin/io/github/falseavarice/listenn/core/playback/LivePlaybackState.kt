package io.github.falseavarice.listenn.core.playback

import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import io.github.falseavarice.listenn.core.data.Book
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.ChapterId
import io.github.falseavarice.listenn.core.playback.session.bookId
import io.github.falseavarice.listenn.core.playback.session.positionInChapter
import io.github.falseavarice.listenn.core.playback.session.realChapterId
import io.github.falseavarice.listenn.core.playback.session.toMediaIdOrNull

data class LivePlaybackState(
  val bookId: BookId,
  val chapterId: ChapterId,
  val positionMs: Long,
  val isPlaying: Boolean,
  val playbackSpeed: Float,
)

internal fun MediaController.livePlaybackStateSnapshot(bookId: BookId? = null): LivePlaybackState? {
  val mediaId = currentMediaItem?.mediaId?.toMediaIdOrNull() ?: return null
  val mediaItemBookId = mediaId.bookId ?: return null
  if (bookId != null && mediaItemBookId != bookId) {
    return null
  }
  val positionMs = currentPosition.takeUnless { it == C.TIME_UNSET || it < 0 } ?: return null
  if (positionMs == 0L && (playbackState == Player.STATE_IDLE || playbackState == Player.STATE_BUFFERING)) return null
  val chapterId = mediaId.realChapterId ?: return null
  val positionInChapter = mediaId.positionInChapter(positionMs) ?: return null
  val isPlaying = when {
    playbackState == Player.STATE_ENDED || playbackState == Player.STATE_IDLE -> false
    else -> playWhenReady
  }
  return LivePlaybackState(
    bookId = mediaItemBookId,
    chapterId = chapterId,
    positionMs = positionInChapter,
    isPlaying = isPlaying,
    playbackSpeed = playbackParameters.speed,
  )
}

fun Book.overlay(livePlaybackState: LivePlaybackState): Book {
  return if (livePlaybackState.bookId == id && livePlaybackState.chapterId in content.chapters) {
    update {
      it.copy(
        currentChapter = livePlaybackState.chapterId,
        positionInChapter = livePlaybackState.positionMs,
        playbackSpeed = livePlaybackState.playbackSpeed,
      )
    }
  } else {
    this
  }
}
