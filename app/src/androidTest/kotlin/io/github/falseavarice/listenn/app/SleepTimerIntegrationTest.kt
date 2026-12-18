package io.github.falseavarice.listenn.app

import android.content.Context
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import dev.zacsweers.metro.Inject
import io.github.falseavarice.listenn.core.common.rootGraphAs
import io.github.falseavarice.listenn.core.data.BookContent
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.Chapter
import io.github.falseavarice.listenn.core.data.ChapterId
import io.github.falseavarice.listenn.core.data.MarkData
import io.github.falseavarice.listenn.core.data.repo.BookContentRepo
import io.github.falseavarice.listenn.core.data.repo.ChapterRepo
import io.github.falseavarice.listenn.core.data.store.CurrentBookStore
import io.github.falseavarice.listenn.core.data.store.FadeOutStore
import io.github.falseavarice.listenn.core.playback.PlayerController
import io.github.falseavarice.listenn.core.playback.playstate.PlayStateManager
import io.github.falseavarice.listenn.core.sleeptimer.SleepTimer
import io.github.falseavarice.listenn.core.sleeptimer.SleepTimerMode
import io.github.falseavarice.listenn.core.sleeptimer.SleepTimerState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.io.File
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

class SleepTimerIntegrationTest {

  @Inject
  lateinit var playerController: PlayerController

  @field:[Inject CurrentBookStore]
  lateinit var currentBookStore: DataStore<BookId?>

  @Inject
  lateinit var bookContentRepo: BookContentRepo

  @Inject
  lateinit var chapterRepo: ChapterRepo

  @Inject
  lateinit var sleepTimer: SleepTimer

  @Inject
  lateinit var playStateManager: PlayStateManager

  @field:[Inject FadeOutStore]
  lateinit var fadeOutStore: DataStore<Duration>

  @Test
  fun testWithTimedMode() = runTest {
    rootGraphAs<TestGraph>().inject(this@SleepTimerIntegrationTest)

    val bookId = prepareTestBook()

    // speed up the tests by using shorter fade out and sleep times
    fadeOutStore.updateData { 1.seconds }

    // play the book and wait for it to start
    playerController.play()
    playStateManager.playStateFlow.first { it == PlayStateManager.PlayState.Playing }

    sleepTimer.enable(SleepTimerMode.TimedWithDuration(3.seconds))

    // wait for the sleep timer to trigger
    sleepTimer.state.first { it == SleepTimerState.Disabled }
    playStateManager.playStateFlow.first { it == PlayStateManager.PlayState.Paused }

    assertTrue(bookContentRepo.get(bookId)!!.positionInChapter > 0)
  }

  @Test
  fun testWithEndOfChapterMode() = runTest {
    rootGraphAs<TestGraph>().inject(this@SleepTimerIntegrationTest)

    val bookId = prepareTestBook()

    // The first chapter mark lasts one second. Arm the timer before playback can cross it.
    sleepTimer.enable(SleepTimerMode.EndOfChapter)
    playerController.play()

    sleepTimer.state.first { it == SleepTimerState.Disabled }
    playStateManager.playStateFlow.first { it == PlayStateManager.PlayState.Paused }

    val savedPosition = bookContentRepo.flow(bookId)
      .first { it != null && it.positionInChapter >= CHAPTER_BOUNDARY_MS }!!.positionInChapter
    assertTrue(savedPosition <= CHAPTER_BOUNDARY_MS + 250L, "Playback paused at ${savedPosition}ms")
  }

  private suspend fun prepareTestBook(): BookId {
    val audioFile = copyTestAudioFile()

    val bookId = BookId(Uuid.random().toString())
    val chapterId = ChapterId(audioFile.toUri())

    val chapter = Chapter(
      id = chapterId,
      duration = 119210,
      name = "Test Chapter",
      fileLastModified = Instant.EPOCH,
      markData = listOf(
        MarkData(startMs = 0, name = "Mark 1"),
        MarkData(startMs = CHAPTER_BOUNDARY_MS, name = "Mark 2"),
      ),
      fileSize = 0,
    )

    val bookContent = BookContent(
      id = bookId,
      playbackSpeed = 1.0f,
      skipSilence = false,
      isActive = true,
      lastPlayedAt = Instant.now(),
      author = "Test Author",
      name = "Test Audio Book",
      addedAt = Instant.now(),
      chapters = listOf(chapterId),
      currentChapter = chapterId,
      positionInChapter = 0L,
      cover = null,
      gain = 0f,
      genre = null,
      narrator = null,
      series = null,
      part = null,
    )

    bookContentRepo.put(bookContent)
    chapterRepo.put(chapter)

    currentBookStore.updateData { bookId }

    return bookId
  }

  private fun copyTestAudioFile(): File {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val outputFile = File(context.filesDir, "auphonic_chapters_demo.m4a")
    InstrumentationRegistry.getInstrumentation().context.assets
      .open("auphonic_chapters_demo.m4a").use { inputStream ->
        outputFile.outputStream().use { outputStream ->
          inputStream.copyTo(outputStream)
        }
      }
    return outputFile
  }

  private companion object {
    const val CHAPTER_BOUNDARY_MS = 1_000L
  }
}
