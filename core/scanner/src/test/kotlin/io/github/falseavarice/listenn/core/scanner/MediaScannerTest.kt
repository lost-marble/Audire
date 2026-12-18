package io.github.falseavarice.listenn.core.scanner

import android.content.Context
import android.graphics.Bitmap
import androidx.core.net.toFile
import androidx.core.net.toUri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.ChapterId
import io.github.falseavarice.listenn.core.data.folders.FolderType
import io.github.falseavarice.listenn.core.data.repo.BookContentRepo
import io.github.falseavarice.listenn.core.data.repo.BookContentRepoImpl
import io.github.falseavarice.listenn.core.data.repo.BookRepositoryImpl
import io.github.falseavarice.listenn.core.data.repo.ChapterRepoImpl
import io.github.falseavarice.listenn.core.data.repo.internals.AppDb
import io.github.falseavarice.listenn.core.data.repo.internals.dao.BookActivity
import io.github.falseavarice.listenn.core.data.repo.internals.dao.BookContentDao
import io.github.falseavarice.listenn.core.data.toUri
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFile
import io.github.falseavarice.listenn.core.documentfile.FileBasedDocumentFactory
import io.github.falseavarice.listenn.core.documentfile.FileBasedDocumentFile
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@RunWith(AndroidJUnit4::class)
class MediaScannerTest {

  @Test
  fun singleFileDeletion() = test {
    val audiobookFolder = folder("audiobooks")

    val book1 = File(audiobookFolder, "book1")
    val book1Chapters = listOf(
      audioFile(book1, "1.mp3"),
      audioFile(book1, "2.mp3"),
      audioFile(book1, "10.mp3"),
    )

    scan(FolderType.Root, audiobookFolder)

    book1Chapters.first().delete()

    scan(FolderType.Root, audiobookFolder)

    assertBookContents(
      BookContentView(
        id = book1,
        chapters = book1Chapters.drop(1),
      ),
    )
  }

  @Test
  fun metadataPreservedOnDeletion() = test {
    val audiobookFolder = folder("audiobooks")

    val book1 = File(audiobookFolder, "book1")
    val book1Id = BookId(book1.toUri())
    val book1Chapters = listOf(
      audioFile(book1, "1.mp3"),
      audioFile(book1, "2.mp3"),
      audioFile(book1, "10.mp3"),
    )

    scan(FolderType.Root, audiobookFolder)

    val contentWithPositionAtLastChapter =
      bookContentRepo.get(BookId(book1.toUri()))!!.copy(currentChapter = ChapterId(book1Chapters.last().toUri()))
    bookContentRepo.put(contentWithPositionAtLastChapter)

    book1Chapters.forEach { it.toUri().toFile().delete() }

    scan(FolderType.Root, audiobookFolder)

    assertBookContents()
    assertEquals(contentWithPositionAtLastChapter.copy(isActive = false), bookContentRepo.get(book1Id))
    audioFile(book1, "1.mp3")
    audioFile(book1, "2.mp3")
    audioFile(book1, "10.mp3")
    scan(FolderType.Root, audiobookFolder)

    assertEquals(expected = contentWithPositionAtLastChapter, actual = bookContentRepo.get(book1Id))
  }

  @Test
  fun reconnectingASourceRestoresItsSavedChapterAndPosition() = test {
    val audiobookFolder = folder("audiobooks")
    val bookFolder = File(audiobookFolder, "book1")
    audioFile(bookFolder, "1.mp3")
    val secondChapter = audioFile(bookFolder, "2.mp3")
    scan(FolderType.Root, audiobookFolder)

    val bookId = BookId(bookFolder.toUri())
    val saved = bookContentRepo.get(bookId)!!.copy(
      currentChapter = ChapterId(secondChapter.toUri()),
      positionInChapter = 500L,
    )
    bookContentRepo.put(saved)

    scan()
    assertEquals(saved.copy(isActive = false), bookContentRepo.get(bookId))

    scan(FolderType.Root, audiobookFolder)
    assertEquals(saved, bookContentRepo.get(bookId))
  }

  @Test
  fun multipleRoots() = test {
    val audiobookFolder1 = folder("audiobooks1")

    val topFileBook = audioFile(parent = audiobookFolder1, "test.mp3")

    val book1 = File(audiobookFolder1, "book1")
    val book1Chapters = listOf(
      audioFile(book1, "1.mp3"),
      audioFile(book1, "2.mp3"),
      audioFile(book1, "10.mp3"),
    )

    val audiobookFolder2 = folder("audiobooks1")

    val book2 = File(audiobookFolder2, "book2")
    val book2Chapters = listOf(audioFile(book2, "1.mp3"))

    scan(FolderType.Root, audiobookFolder1, audiobookFolder2)

    assertBookContents(
      BookContentView(topFileBook, chapters = listOf(topFileBook)),
      BookContentView(book1, chapters = book1Chapters),
      BookContentView(book2, chapters = book2Chapters),
    )
  }

  @Test
  fun scanRoot() = test {
    val audiobookFolder = folder("audiobooks1")

    val topFileBook = audioFile(parent = audiobookFolder, "test.mp3")

    val book1 = File(audiobookFolder, "book1")
    val book1Chapters = listOf(
      audioFile(book1, "1.mp3"),
      audioFile(book1, "2.mp3"),
      audioFile(book1, "10.mp3"),
    )

    val book2 = File(audiobookFolder, "book2")
    val book2Chapters = listOf(
      audioFile(book2, "1.mp3"),
      audioFile(book2, "2.mp3"),
      audioFile(book2, "10.mp3"),
    )

    scan(FolderType.Root, audiobookFolder)

    assertBookContents(
      BookContentView(topFileBook, chapters = listOf(topFileBook)),
      BookContentView(book1, chapters = book1Chapters),
      BookContentView(book2, chapters = book2Chapters),
    )
  }

  @Test
  fun scanSingleFile() = test {
    val book = audioFile(parent = folder("audiobooks1"), "test.mp3")
    scan(FolderType.SingleFile, book)
    assertBookContents(
      BookContentView(book, chapters = listOf(book)),
    )
  }

  @Test
  fun scanSingleFolder() = test {
    val folder = folder("book")
    val book = audioFile(parent = folder, "test.mp3")
    scan(FolderType.SingleFolder, folder)
    assertBookContents(
      BookContentView(folder, chapters = listOf(book)),
    )
  }

  @Test
  fun newBookReusesFirstChapterMetadata() = test {
    val folder = folder("book")
    audioFile(parent = folder, "1.mp3")
    audioFile(parent = folder, "2.mp3")

    scan(FolderType.SingleFolder, folder)

    assertEquals(expected = 2, actual = analyzeCalls)
  }

  @Test
  fun scanAuthor() = test {
    val audioBooks = folder("audiobooks")

    val book1 = audioFile(parent = audioBooks, "test.mp3")

    val book2 = audioFile(parent = audioBooks, "author1/test.mp3")

    val book3 = File(audioBooks, "author1/book1")
    val book3Chapter1 = audioFile(parent = book3, "c1.mp3")
    val book3Chapter2 = audioFile(parent = book3, "c2.mp3")

    val book4 = File(audioBooks, "author1/book2")
    val book4Chapter1 = audioFile(book4, "a.mp3")

    scan(FolderType.Author, audioBooks)
    assertBookContents(
      BookContentView(book1, chapters = listOf(book1)),
      BookContentView(book2, chapters = listOf(book2)),
      BookContentView(book3, chapters = listOf(book3Chapter1, book3Chapter2)),
      BookContentView(book4, chapters = listOf(book4Chapter1)),
    )
  }

  @Test
  fun scanAuthorParsesEachBookOnce() = test {
    val audioBooks = folder("audiobooks")

    audioFile(parent = audioBooks, "test.mp3")
    audioFile(parent = audioBooks, "author1/test.mp3")
    audioFile(parent = File(audioBooks, "author1/book1"), "c1.mp3")
    audioFile(parent = File(audioBooks, "author1/book1"), "c2.mp3")
    audioFile(parent = File(audioBooks, "author1/book2"), "a.mp3")

    scan(FolderType.Author, audioBooks)

    assertEquals(expected = 4, actual = scannedBooks.size)
  }

  @Test
  fun partialScan() = test {
    val dir = folder("book")
    audioFile(dir, "1.mp3")
    val second = audioFile(dir, "2.mp3")
    scan(FolderType.SingleFolder, dir)
    val id = BookId(dir.toUri())
    val saved = bookContentRepo.get(id)!!.copy(currentChapter = ChapterId(second.toUri()), positionInChapter = 500L)
    bookContentRepo.put(saved)
    val hidden = File(dir, "2.unavailable")
    check(second.renameTo(hidden))
    scan(FolderType.SingleFolder, dir)
    scan(FolderType.SingleFolder, dir)
    val partial = BookContentRepoImpl(db.bookContentDao()).get(id)!!
    assertEquals(saved.currentChapter, partial.missingChapter)
    assertEquals(500L, partial.missingPositionMs)
    check(hidden.renameTo(second))
    scan(FolderType.SingleFolder, dir)
    assertEquals(saved, bookContentRepo.get(id))
  }

  @Test
  fun failedCoverSave() = test {
    val dir = folder("book")
    audioFile(dir, "1.mp3")
    scan(FolderType.SingleFolder, dir)
    val id = BookId(dir.toUri())
    val old = File(dir, "previous.png").also { it.writeText("existing") }
    bookRepo.updateBook(id) { it.copy(cover = old) }
    val blocked = File(dir, "bookCovers").also { it.writeText("blocks directory creation") }
    check(blocked.isFile)
    val context = mockk<Context>()
    every { context.filesDir } returns dir
    val saver = CoverSaver(bookRepo, context)
    saver.save(id, Bitmap.createBitmap(10, 10, Bitmap.Config.ARGB_8888))
    assertEquals(true, old.exists())
    assertEquals(old, bookRepo.get(id)!!.content.cover)
  }

  @Test
  fun newerListeningProgressWinsWhenAChapterReturns() = test {
    val dir = folder("book")
    val first = audioFile(dir, "1.mp3")
    val second = audioFile(dir, "2.mp3")
    scan(FolderType.SingleFolder, dir)
    val id = BookId(dir.toUri())
    bookRepo.updateBook(id) { it.copy(currentChapter = ChapterId(second.toUri()), positionInChapter = 500) }
    val hidden = File(dir, "2.unavailable")
    check(second.renameTo(hidden))
    scan(FolderType.SingleFolder, dir)
    bookRepo.updateBook(id) { it.copy(positionInChapter = 250) }
    check(hidden.renameTo(second))
    scan(FolderType.SingleFolder, dir)
    val restored = bookContentRepo.get(id)!!
    assertEquals(ChapterId(first.toUri()), restored.currentChapter)
    assertEquals(250L, restored.positionInChapter)
    assertEquals(null, restored.missingChapter)
  }

  @Test
  fun incompleteListingDoesNotPruneLibrary() = test {
    val dir = folder("book")
    audioFile(dir, "1.mp3")
    scan(FolderType.SingleFolder, dir)
    val unreadable = object : CachedDocumentFile by FileBasedDocumentFile(dir) {
      override fun childrenForScan(): List<CachedDocumentFile> = throw IOException("unavailable")
    }
    assertFailsWith<IOException> { scanner.scan(mapOf(FolderType.Root to listOf(unreadable))) }
    assertEquals(1, bookRepo.all().size)
  }

  @Test
  fun scanAndPositionSaveUseOneWriterAndSkipUnchangedRows() = test {
    val dir = folder("book")
    audioFile(dir, "1.mp3")
    scan(FolderType.SingleFolder, dir)
    val id = BookId(dir.toUri())
    val real = db.bookContentDao()
    val started = CompletableDeferred<Unit>()
    val resumeScan = CompletableDeferred<Unit>()
    var writes = 0
    val gated = object : BookContentDao by real {
      override suspend fun updateActivity(changes: List<BookActivity>) {
        writes++
        check(started.complete(Unit))
        resumeScan.await()
        real.updateActivity(changes)
      }
    }
    val store = BookContentRepoImpl(gated)
    store.setAllInactiveExcept(listOf(id))
    assertEquals(0, writes)
    coroutineScope {
      launch { store.setAllInactiveExcept(emptyList()) }
      started.await()
      launch(start = CoroutineStart.UNDISPATCHED) {
        store.update(id) { it!!.copy(positionInChapter = 500L) }
      }
      check(resumeScan.complete(Unit))
    }
    val persisted = BookContentRepoImpl(real).get(id)!!
    assertEquals(1, writes)
    assertEquals(false, persisted.isActive)
    assertEquals(500L, persisted.positionInChapter)
    assertEquals(persisted, store.get(id))
  }

  @Test
  fun manualCoverWinsOverStaleScan() = test {
    val dir = folder("book")
    audioFile(dir, "1.mp3")
    scan(FolderType.SingleFolder, dir)
    val snapshot = bookRepo.all().single()
    val manual = File(dir, "manual.png").also { it.writeText("manual") }
    val scanned = File(dir, "scanned.png").also { it.writeText("scan") }
    bookRepo.updateBook(snapshot.id) { it.copy(cover = manual) }
    CoverSaver(bookRepo, mockk()).setBookCover(scanned, snapshot.id, snapshot)
    assertEquals(manual, bookRepo.get(snapshot.id)!!.content.cover)
    assertEquals(true, manual.exists())
    assertEquals(false, scanned.exists())
  }

  private fun test(test: suspend TestEnvironment.() -> Unit) {
    runTest {
      TestEnvironment().use { test(it) }
    }
  }

  private class TestEnvironment : Closeable {

    val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDb::class.java)
      .allowMainThreadQueries()
      .build()
    val bookContentRepo = BookContentRepoImpl(db.bookContentDao())
    private val chapterRepo = ChapterRepoImpl(db.chapterDao())
    private val mediaAnalyzer = mockk<MediaAnalyzer>()
    var analyzeCalls = 0
    private val scannedRepo = ScannedBooksRecordingRepo(bookContentRepo)
    val scannedBooks: List<BookId> get() = scannedRepo.scannedBooks
    val scanner = MediaScanner(
      contentRepo = scannedRepo,
      chapterParser = ChapterParser(
        chapterRepo = chapterRepo,
        mediaAnalyzer = mediaAnalyzer,
      ),
      bookParser = BookParser(
        contentRepo = bookContentRepo,
        mediaAnalyzer = mediaAnalyzer,
        fileFactory = FileBasedDocumentFactory,
      ),
      deviceHasPermissionBug = mockk(),
    )

    val bookRepo = BookRepositoryImpl(chapterRepo, bookContentRepo)

    private val root: File = Files.createTempDirectory(this::class.java.canonicalName!!).toFile()

    suspend fun scan(
      type: FolderType = FolderType.Root,
      vararg roots: File,
    ) {
      scanner.scan(mapOf(type to roots.map(::FileBasedDocumentFile)))
    }

    @IgnorableReturnValue
    fun audioFile(
      parent: File,
      name: String,
    ): File {
      check(name.endsWith(".mp3"))
      return File(parent, name)
        .also {
          it.parentFile?.mkdirs()
          check(it.createNewFile())
        }
        .also {
          coEvery { mediaAnalyzer.analyze(any()) } coAnswers {
            analyzeCalls++
            Metadata(
              duration = 1000L,
              artist = "Author",
              album = "Book Name",
              fileName = "Chapter",
              chapters = emptyList(),
              title = "Title",
              genre = "Genre",
              narrator = "Narrator",
              series = "Series",
              part = "Part",
            )
          }
        }
    }

    fun folder(name: String): File {
      return File(root, name)
        .also { it.mkdirs() }
    }

    suspend fun assertBookContents(vararg expected: BookContentView) {
      bookRepo.all()
        .map {
          BookContentView(
            id = it.id.toUri().toFile(),
            chapters = it.content.chapters.map { chapter ->
              chapter.toUri().toFile()
            },
          )
        }
        .let { actual ->
          assertEquals(
            expected = expected.sortedBy { it.id },
            actual = actual.sortedBy { it.id },
          )
        }
    }

    override fun close() {
      db.close()
      root.deleteRecursively()
    }
  }

  data class BookContentView(
    val id: File,
    val chapters: List<File>,
  )

  private class ScannedBooksRecordingRepo(private val delegate: BookContentRepo) : BookContentRepo by delegate {

    val scannedBooks = mutableListOf<BookId>()

    override suspend fun setAllInactiveExcept(ids: List<BookId>) {
      scannedBooks += ids
      delegate.setAllInactiveExcept(ids)
    }
  }
}
