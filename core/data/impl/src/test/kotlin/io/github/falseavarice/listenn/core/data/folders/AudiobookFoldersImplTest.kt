package io.github.falseavarice.listenn.core.data.folders

import android.content.Context
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.falseavarice.listenn.core.data.repo.internals.MemoryDataStore
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFile
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFileFactory
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class AudiobookFoldersImplTest {
  private val uri = "content://com.android.externalstorage.documents/document/primary%3AAudiobooks%2FBook.m4b".toUri()
  private val context = ApplicationProvider.getApplicationContext<Context>()
  private val type = FolderType.SingleFile
  private val document = mockk<CachedDocumentFile>()
  private val factory = mockk<CachedDocumentFileFactory> {
    every { create(uri) } returns document
  }
  private var canRead = false
  private val folders = AudiobookFoldersImpl(
    rootAudioBookFoldersStore = MemoryDataStore(emptySet()),
    singleFolderAudiobookFoldersStore = MemoryDataStore(emptySet()),
    singleFileAudiobookFoldersStore = MemoryDataStore(setOf(uri)),
    authorAudiobookFoldersStore = MemoryDataStore(emptySet()),
    context = context,
    cachedDocumentFileFactory = factory,
    analytics = mockk(relaxed = true),
    persistedUriPermissions = object : PersistedUriPermissions {
      override fun persistedUris() = if (canRead) setOf(uri) else emptySet()
    },
  )

  @Test
  fun `registered source stays visible when its grant is missing`() = runTest {
    val source = folders.sources().first().single()

    assertEquals(uri, source.uri)
    assertEquals(type, source.type)
    assertNull(source.documentFile)
    assertTrue(folders.hasAnyFolders())
    assertTrue(folders.all().first().getValue(type).isEmpty())
  }

  @Test
  fun `a granted source with missing storage can be reconnected`() = runTest {
    canRead = true
    every { document.isFile } returns false

    assertNull(folders.sources().first().single().documentFile)
  }

  @Test
  fun `regranting the same source updates its availability without creating another registration`() = runTest {
    every { document.isFile } returns true
    val snapshots = Channel<List<AudiobookSource>>(Channel.UNLIMITED)
    val observer = backgroundScope.launch { folders.sources().collect { snapshots.send(it) } }
    assertNull(snapshots.receive().single().documentFile)

    canRead = true
    assertFalse(folders.add(uri, type))

    assertEquals(document, snapshots.receive().single().documentFile)
    observer.cancel()
  }
}
