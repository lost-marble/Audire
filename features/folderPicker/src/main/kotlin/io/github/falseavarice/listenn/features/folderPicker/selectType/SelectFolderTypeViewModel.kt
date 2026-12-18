package io.github.falseavarice.listenn.features.folderPicker.selectType

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.documentfile.provider.DocumentFile
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import io.github.falseavarice.listenn.core.common.DispatcherProvider
import io.github.falseavarice.listenn.core.data.audioFileCount
import io.github.falseavarice.listenn.core.data.folders.FolderType
import io.github.falseavarice.listenn.core.data.isAudioFile
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFile
import io.github.falseavarice.listenn.core.documentfile.CachedDocumentFileFactory
import io.github.falseavarice.listenn.core.documentfile.nameWithoutExtension
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.Navigator
import io.github.falseavarice.listenn.navigation.Origin
import kotlinx.coroutines.withContext

@AssistedInject
class SelectFolderTypeViewModel(
  private val dispatcherProvider: DispatcherProvider,
  private val navigator: Navigator,
  private val documentFileFactory: CachedDocumentFileFactory,
  @Assisted
  private val uri: Uri,
  @Assisted
  private val documentFile: DocumentFile,
  @Assisted
  private val origin: Origin,
) {

  private var selectedFolderMode by mutableStateOf<FolderMode?>(null)

  private fun CachedDocumentFile.defaultFolderMode(): FolderMode {
    return when {
      name in listOf("Audiobooks", "Hörbücher") -> FolderMode.Audiobooks
      children.any { it.isAudioFile() } && children.any { it.isDirectory } -> FolderMode.Audiobooks
      children.any { it.isAudioFile() && it.length > 200_000_000 } -> FolderMode.Audiobooks
      else -> FolderMode.SingleBook
    }
  }

  internal fun setFolderMode(folderMode: FolderMode) {
    selectedFolderMode = folderMode
  }

  internal fun onCloseClick() {
    navigator.goBack()
  }

  internal fun add() {
    val type = when (selectedFolderMode) {
      FolderMode.Audiobooks -> FolderType.Root
      FolderMode.SingleBook -> FolderType.SingleFolder
      FolderMode.Authors -> FolderType.Author
      null -> return
    }
    navigator.goTo(Destination.ImportAudiobooks(uri, type, origin))
  }

  @Composable
  internal fun viewState(): SelectFolderTypeViewState {
    val documentFile: CachedDocumentFile = remember {
      documentFileFactory.create(documentFile.uri)
    }
    LaunchedEffect(documentFile) {
      if (selectedFolderMode == null) {
        val suggestedMode = withContext(dispatcherProvider.io) { documentFile.defaultFolderMode() }
        if (selectedFolderMode == null) selectedFolderMode = suggestedMode
      }
    }
    val mode = selectedFolderMode
    var books: List<SelectFolderTypeViewState.Book>? by remember(mode) {
      mutableStateOf(null)
    }
    LaunchedEffect(mode) {
      if (mode == null) return@LaunchedEffect
      books = withContext(dispatcherProvider.io) {
        val candidates = when (mode) {
          FolderMode.Audiobooks -> {
            documentFile.children.map { child ->
              SelectFolderTypeViewState.Book(
                name = child.nameWithoutExtension(),
                fileCount = child.audioFileCount(),
              )
            }
          }
          FolderMode.SingleBook -> {
            listOf(
              SelectFolderTypeViewState.Book(
                name = documentFile.nameWithoutExtension(),
                fileCount = documentFile.audioFileCount(),
              ),
            )
          }
          FolderMode.Authors -> {
            documentFile.children.flatMap { author ->
              val authorName = author.nameWithoutExtension()
              if (author.isAudioFile()) {
                listOf(
                  SelectFolderTypeViewState.Book(
                    name = author.nameWithoutExtension(),
                    fileCount = author.audioFileCount(),
                  ),
                )
              } else {
                author.children.map { child ->
                  SelectFolderTypeViewState.Book(
                    name = "${child.nameWithoutExtension()} ($authorName)",
                    fileCount = child.audioFileCount(),
                  )
                }
              }
            }
          }
        }
        candidates.filter { it.fileCount > 0 }
      }
    }
    return SelectFolderTypeViewState(
      books = books.orEmpty(),
      selectedFolderMode = mode,
      loading = books == null,
      noBooksDetected = books?.isEmpty() == true,
      addButtonVisible = !books.isNullOrEmpty(),
    )
  }

  @AssistedFactory
  interface Factory {
    fun create(
      uri: Uri,
      documentFile: DocumentFile,
      origin: Origin,
    ): SelectFolderTypeViewModel
  }
}
