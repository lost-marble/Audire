package io.github.falseavarice.listenn.core.scanner

import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.falseavarice.listenn.core.data.folders.AudiobookFolders
import io.github.falseavarice.listenn.core.data.folders.AudiobookSource
import io.github.falseavarice.listenn.core.data.folders.DocumentFileWithUri
import io.github.falseavarice.listenn.core.data.folders.FolderType
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFile
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.runner.RunWith
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class MediaScanTriggerTest {
  private val uri = mockk<Uri>()
  private val source = mockk<CachedDocumentFile>()
  private val type = FolderType.SingleFile
  private val folders = mockk<AudiobookFolders>(relaxed = true) {
    coEvery { add(uri, type) } returns true
    every { all() } returns flowOf(mapOf(type to listOf(DocumentFileWithUri(source, uri))))
  }
  private val scanner = mockk<MediaScanner>()
  private val trigger = MediaScanTrigger(folders, scanner, mockk(relaxed = true), mockk(relaxed = true))

  @Test
  fun `verified playable source is kept`() = runTest {
    coEvery { scanner.scanSource(source, type) } returns 1

    assertEquals(MediaScanTrigger.ImportResult.Imported, trigger.importSource(uri, type))
    coVerify(exactly = 0) { folders.remove(any(), any()) }
  }

  @Test
  fun `new source without playable audio is removed`() = runTest {
    coEvery { scanner.scanSource(source, type) } returns 0

    assertEquals(MediaScanTrigger.ImportResult.NoPlayableAudio, trigger.importSource(uri, type))
    coVerify { folders.remove(uri, type) }
  }

  @Test
  fun `permission failure never starts a scan`() = runTest {
    coEvery { folders.add(uri, type) } throws SecurityException()

    assertEquals(MediaScanTrigger.ImportResult.AccessDenied, trigger.importSource(uri, type))
  }

  @Test
  fun `failed reconnect retains the registered source`() = runTest {
    coEvery { folders.add(uri, type) } returns false
    coEvery { scanner.scanSource(source, type) } returns 0

    assertEquals(MediaScanTrigger.ImportResult.NoPlayableAudio, trigger.importSource(uri, type))
    coVerify(exactly = 0) { folders.remove(any(), any()) }
  }

  @Test
  fun `rescan reports inaccessible sources and still scans readable books`() = runBlocking {
    every { folders.sources() } returns flowOf(
      listOf(AudiobookSource(uri, type, source), AudiobookSource(mockk(), type, null)),
    )
    val scanned = CompletableDeferred<Unit>()
    coEvery { scanner.scan(mapOf(type to listOf(source))) } answers { scanned.complete(Unit) }

    trigger.scan()

    withTimeout(5_000) { scanned.await() }
    assertTrue(trigger.hasUnavailableSources.value)
  }
}
