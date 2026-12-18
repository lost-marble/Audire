package io.github.falseavarice.listenn.core.playback.player

import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.test.utils.FakeMediaSource
import androidx.media3.test.utils.FakeTimeline
import androidx.media3.test.utils.TestExoPlayerBuilder
import androidx.media3.test.utils.robolectric.TestPlayerRunHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.falseavarice.listenn.core.common.DispatcherProvider
import io.github.falseavarice.listenn.core.data.Book
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.Chapter
import io.github.falseavarice.listenn.core.data.ChapterId
import io.github.falseavarice.listenn.core.data.ChapterMark
import io.github.falseavarice.listenn.core.data.MarkData
import io.github.falseavarice.listenn.core.data.repo.BookRepository
import io.github.falseavarice.listenn.core.logging.api.LogWriter
import io.github.falseavarice.listenn.core.logging.api.Logger
import io.github.falseavarice.listenn.core.playback.MemoryDataStore
import io.github.falseavarice.listenn.core.playback.audio.EqualizerAudioProcessor
import io.github.falseavarice.listenn.core.playback.session.CustomCommand
import io.github.falseavarice.listenn.core.playback.session.MediaItemProvider
import io.github.falseavarice.listenn.core.playback.session.realChapterId
import io.github.falseavarice.listenn.core.playback.session.search.book
import io.github.falseavarice.listenn.core.playback.session.toMediaIdOrNull
import io.github.falseavarice.listenn.core.sleeptimer.SleepTimer
import io.github.falseavarice.listenn.core.sleeptimer.SleepTimerMode
import io.github.falseavarice.listenn.core.sleeptimer.SleepTimerState
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import java.time.Instant
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.uuid.Uuid

@RunWith(AndroidJUnit4::class)
class ListennPlayerTest {

  init {
    Logger.install(
      object : LogWriter {
        override fun log(
          severity: Logger.Severity,
          message: String,
          throwable: Throwable?,
        ) {
          println("$severity: $message")
          throwable?.printStackTrace()
        }
      },
    )
  }

  private val rewindTimeStore = MemoryDataStore(2)
  private val fastForwardTimeStore = MemoryDataStore(2)
  private val autoRewindAmountStore = MemoryDataStore(2)

  private val internalPlayer = TestExoPlayerBuilder(ApplicationProvider.getApplicationContext())
    .setMediaSourceFactory(
      mockk {
        every { createMediaSource(any()) } answers {
          val mediaItem = arg<MediaItem>(0)
          val mediaId = mediaItem.mediaId
          val chapter = currentBook.chapters.single {
            it.id == mediaId.toMediaIdOrNull()!!.realChapterId
          }
          FakeMediaSource(
            FakeTimeline(
              FakeTimeline.TimelineWindowDefinition.Builder()
                .setPeriodCount(1)
                .setSeekable(true)
                .setDurationUs(TimeUnit.MILLISECONDS.toMicros(chapter.duration))
                .setMediaItem(mediaItem)
                .build(),
            ),
          )
        }
      },
    )
    .build()

  private val scope = TestScope()
  private val mediaItemProvider = MediaItemProvider(mockk(), mockk(), mockk(), mockk(), mockk(), mockk())
  private val bookId = BookId(Uuid.random().toString())
  private lateinit var currentBook: Book
  private val sleepTimer = FakeSleepTimer()
  private val repository = mockk<BookRepository> {
    coEvery { get(bookId) } answers { currentBook }
    coEvery { updateBook(any(), any()) } just Runs
  }
  private val player = ListennPlayer(
    player = internalPlayer,
    repo = repository,
    currentBookStoreId = MemoryDataStore<BookId?>(bookId),
    rewindTimeStore = rewindTimeStore,
    fastForwardTimeStore = fastForwardTimeStore,
    autoRewindAmountStore = autoRewindAmountStore,
    scope = scope,
    mediaItemProvider = mediaItemProvider,
    volumeGain = mockk(relaxed = true),
    equalizerAudioProcessor = EqualizerAudioProcessor(),
    sleepTimer = sleepTimer,
    analytics = mockk(relaxed = true),
    queue = mockk(relaxed = true),
    dispatchers = DispatcherProvider(io = StandardTestDispatcher(scope.testScheduler)),
  )

  @Test
  fun `fast forward crosses multiple clipped marks and files`() = scope.runTest {
    setMediaItems(
      List(3) {
        chapter(
          ChapterMark(startMs = 0, endMs = 5_000, name = null),
          ChapterMark(startMs = 5_001, endMs = 10_002, name = null),
        )
      },
    )
    fastForwardTimeStore.updateData { 17 }
    player.prepare()
    awaitReady()
    player.seekToNext()
    player.shouldHavePosition(3, 2_000)
  }

  @Test
  fun `rewind crosses multiple marks and clamps to the first item`() = scope.runTest {
    setMediaItems(List(4) { chapter(ChapterMark(startMs = 0, endMs = 5_001, name = null)) })
    rewindTimeStore.updateData { 12 }
    player.seekTo(3, 3_000)
    player.prepare()
    awaitReady()
    player.seekToPrevious()
    player.shouldHavePosition(1, 1_000)
    player.seekToPrevious()
    player.shouldHavePosition(0, 0)
  }

  @Test
  fun `cold bookmark selection overrides the persisted resume point`() = scope.runTest {
    val first = chapter(ChapterMark(startMs = 0, endMs = 5_001, name = null))
    val second = chapter(ChapterMark(startMs = 0, endMs = 8_001, name = null))
    currentBook = book(listOf(first, second), bookId, positionInChapter = 1_000)
    val prepared = player.prepareBook(CustomCommand.PrepareBook(bookId, second.id, 4_000))
    assertEquals(true, prepared)
    awaitReady()
    player.shouldHavePosition(1, 4_000)
  }

  @Test
  fun `a delayed selection cannot overwrite a newer seek on the loaded book`() = scope.runTest {
    val chapter = chapter(ChapterMark(startMs = 0, endMs = 10_001, name = null))
    setMediaItems(listOf(chapter))
    awaitReady()
    val other = BookId("other")
    val delayed = CompletableDeferred<Book>()
    coEvery { repository.get(other) } coAnswers { delayed.await() }
    val stale = async { player.prepareBook(CustomCommand.PrepareBook(other)) }
    runCurrent()
    assertEquals(true, player.prepareBook(CustomCommand.PrepareBook(bookId, chapter.id, 6_000)))
    check(delayed.complete(book(listOf(chapter), other)))
    assertFalse(stale.await())
    player.shouldHavePosition(0, 6_000)
  }

  @Test
  fun `forceSeekToNext jumps to chapters`() = scope.runTest {
    setMediaItems(
      listOf(
        chapter(
          ChapterMark(startMs = 0, endMs = 11_999, name = null),
          ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
        ),
        chapter(
          ChapterMark(startMs = 0, endMs = 11_999, name = null),
          ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
        ),
      ),
    )

    player.prepare()
    awaitReady()
    player.shouldHavePosition(0, 0)

    player.forceSeekToNext()
    player.shouldHavePosition(1, 0)

    player.forceSeekToNext()
    player.shouldHavePosition(2, 0)

    player.forceSeekToNext()
    player.shouldHavePosition(3, 0)

    player.forceSeekToNext()
    player.shouldHavePosition(3, 0)
  }

  @Test
  fun `forceSeekToPrevious jumps to chapters`() = scope.runTest {
    setMediaItems(
      listOf(
        chapter(
          ChapterMark(startMs = 0, endMs = 11_999, name = null),
          ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
        ),
        chapter(
          ChapterMark(startMs = 0, endMs = 11_999, name = null),
          ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
        ),
      ),
    )

    player.seekTo(3, 6_000)
    player.prepare()
    awaitReady()
    player.shouldHavePosition(3, 6_000)

    player.forceSeekToPrevious()
    player.shouldHavePosition(3, 0)

    player.forceSeekToPrevious()
    player.shouldHavePosition(2, 0)

    player.forceSeekToPrevious()
    player.shouldHavePosition(1, 0)

    player.forceSeekToPrevious()
    player.shouldHavePosition(0, 0)
  }

  @Test
  fun `forceSeekToPrevious jumps to previous chapter when in the 2s window`() = scope.runTest {
    setMediaItems(
      listOf(
        chapter(
          ChapterMark(startMs = 0, endMs = 11_999, name = null),
          ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
        ),
        chapter(
          ChapterMark(startMs = 0, endMs = 11_999, name = null),
          ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
        ),
      ),
    )

    player.seekTo(2, 1_000)
    player.prepare()
    awaitReady()
    player.shouldHavePosition(2, 1_000)

    player.forceSeekToPrevious()
    player.shouldHavePosition(1, 0)

    player.seekTo(1, 1_000)
    player.forceSeekToPrevious()
    player.shouldHavePosition(0, 0)
  }

  @Test
  fun `setBook resumes inside matching chapter mark`() = scope.runTest {
    val chapter = chapter(
      ChapterMark(startMs = 0, endMs = 11_999, name = null),
      ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
    )
    setMediaItems(
      chapters = listOf(chapter),
      currentChapter = chapter,
      positionInChapter = 15_000,
    )

    player.prepare()
    awaitReady()

    player.shouldHavePosition(1, 3_000)
  }

  @Test
  fun `end of chapter sleep timer pauses at start of next chapter mark`() = scope.runTest {
    setMediaItems(
      listOf(
        chapter(
          ChapterMark(startMs = 0, endMs = 1_000, name = null),
          ChapterMark(startMs = 1_000, endMs = 2_000, name = null),
        ),
      ),
    )

    player.prepare()
    awaitReady()
    sleepTimer.enable(SleepTimerMode.EndOfChapter)

    TestPlayerRunHelper.play(internalPlayer).untilPlayWhenReadyIs(false)

    player.shouldHavePosition(1, 0)
    assertFalse(player.playWhenReady)
    assertEquals(expected = SleepTimerState.Disabled, actual = sleepTimer.state.value)
  }

  @Test
  fun `end of chapter sleep timer pauses at start of normal file chapter`() = scope.runTest {
    setMediaItems(
      listOf(
        chapter(ChapterMark(startMs = 0, endMs = 1_000, name = null)),
        chapter(ChapterMark(startMs = 0, endMs = 1_000, name = null)),
      ),
    )

    player.prepare()
    awaitReady()
    sleepTimer.enable(SleepTimerMode.EndOfChapter)

    TestPlayerRunHelper.play(internalPlayer).untilPlayWhenReadyIs(false)

    player.shouldHavePosition(1, 0)
    assertFalse(player.playWhenReady)
    assertEquals(expected = SleepTimerState.Disabled, actual = sleepTimer.state.value)
  }

  @Test
  fun `auto rewind clamps to current chapter start after pause threshold`() = scope.runTest {
    setMediaItems(
      listOf(
        chapter(
          ChapterMark(startMs = 0, endMs = 11_999, name = null),
          ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
        ),
      ),
    )

    autoRewindAmountStore.updateData { 5 }

    player.seekTo(1, 3_000)
    player.prepare()
    awaitReady()
    player.shouldHavePosition(1, 3_000)

    var simulatedTime = 1_000_000L
    player.currentTimeMsProvider = { simulatedTime }
    player.pause()

    player.shouldHavePosition(1, 3_000)

    simulatedTime += 15_000L
    player.play()

    player.shouldHavePosition(1, 0)
  }

  @Test
  fun `auto rewind does not rewind if pause duration is under threshold`() = scope.runTest {
    setMediaItems(
      listOf(
        chapter(
          ChapterMark(startMs = 0, endMs = 11_999, name = null),
          ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
        ),
      ),
    )

    autoRewindAmountStore.updateData { 5 }

    player.seekTo(1, 8_000)
    player.prepare()
    awaitReady()
    player.shouldHavePosition(1, 8_000)

    var simulatedTime = 1_000_000L
    player.currentTimeMsProvider = { simulatedTime }
    player.pause()

    simulatedTime += 5_000L
    player.play()

    player.shouldHavePosition(1, 8_000)
  }

  @Test
  fun `auto rewind rewinds by configured amount if pause duration reaches threshold`() = scope.runTest {
    setMediaItems(
      listOf(
        chapter(
          ChapterMark(startMs = 0, endMs = 11_999, name = null),
          ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
        ),
      ),
    )

    autoRewindAmountStore.updateData { 5 }

    player.seekTo(1, 8_000)
    player.prepare()
    awaitReady()
    player.shouldHavePosition(1, 8_000)

    var simulatedTime = 1_000_000L
    player.currentTimeMsProvider = { simulatedTime }
    player.pause()

    simulatedTime += 10_000L
    player.play()

    player.shouldHavePosition(1, 3_000)
  }

  @Test
  fun `setBook does not reset position when same book is already active`() = scope.runTest {
    val chapter = chapter(
      ChapterMark(startMs = 0, endMs = 11_999, name = null),
      ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
    )
    setMediaItems(
      chapters = listOf(chapter),
      currentChapter = chapter,
      positionInChapter = 15_000,
    )

    player.prepare()
    awaitReady()
    player.shouldHavePosition(1, 3_000)

    player.seekTo(1, 4_000)
    player.shouldHavePosition(1, 4_000)

    player.setMediaItem(mediaItemProvider.mediaItem(currentBook))
    runCurrent()

    player.shouldHavePosition(1, 4_000)
  }

  private fun TestScope.setMediaItems(
    chapters: List<Chapter>,
    currentChapter: Chapter = chapters.first(),
    positionInChapter: Long = 0,
  ) {
    currentBook = book(chapters, bookId).update {
      it.copy(
        currentChapter = currentChapter.id,
        positionInChapter = positionInChapter,
      )
    }
    player.setMediaItem(mediaItemProvider.mediaItem(currentBook))
    runCurrent()
  }

  @Test
  fun `forceSeekToPrevious jumps to chapter start when outside the 2s window`() = scope.runTest {
    setMediaItems(
      listOf(
        chapter(
          ChapterMark(startMs = 0, endMs = 11_999, name = null),
          ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
        ),
        chapter(
          ChapterMark(startMs = 0, endMs = 11_999, name = null),
          ChapterMark(startMs = 12_000, endMs = 20_000, name = null),
        ),
      ),
    )

    player.seekTo(2, 3_000)
    player.prepare()
    awaitReady()
    player.shouldHavePosition(2, 3_000)

    player.forceSeekToPrevious()
    player.shouldHavePosition(2, 0)

    player.seekTo(2, 1_000)
    player.forceSeekToPrevious()
    player.shouldHavePosition(1, 0)
  }

  private fun chapter(vararg marks: ChapterMark): Chapter {
    return Chapter(
      id = ChapterId(Uuid.random().toString()),
      name = "chapter",
      duration = marks.maxOf { it.endMs },
      fileLastModified = Instant.EPOCH,
      markData = marks.map {
        MarkData(it.startMs, it.name ?: "mark ")
      },
      fileSize = 0,
    )
  }

  private fun awaitReady() {
    TestPlayerRunHelper.runUntilPlaybackState(internalPlayer, Player.STATE_READY)
  }

  @IgnorableReturnValue
  private fun Player.shouldHavePosition(
    currentMediaItemIndex: Int,
    currentPosition: Long,
  ): Player {
    scope.advanceUntilIdle()
    assertEquals(expected = currentMediaItemIndex, actual = this.currentMediaItemIndex)
    assertEquals(expected = currentPosition, actual = this.currentPosition)
    return this
  }

  private class FakeSleepTimer : SleepTimer {
    override val state: StateFlow<SleepTimerState>
      get() = stateFlow

    private val stateFlow = MutableStateFlow<SleepTimerState>(SleepTimerState.Disabled)

    override fun enable(mode: SleepTimerMode) {
      stateFlow.value = when (mode) {
        is SleepTimerMode.TimedWithDuration -> SleepTimerState.Enabled.WithDuration(mode.duration)
        SleepTimerMode.TimedWithDefault -> error("TimedWithDefault is not used in these tests")
        SleepTimerMode.EndOfChapter -> SleepTimerState.Enabled.WithEndOfChapter
      }
    }

    override fun disable() {
      stateFlow.value = SleepTimerState.Disabled
    }
  }
}
