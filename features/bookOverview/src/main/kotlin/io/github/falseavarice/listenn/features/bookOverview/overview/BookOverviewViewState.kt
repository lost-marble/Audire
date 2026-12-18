package io.github.falseavarice.listenn.features.bookOverview.overview

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.BookSortOrder

@Immutable
data class BookOverviewViewState(
  val books: Map<BookOverviewCategory, Map<BookId, State<BookOverviewItemViewState>>>,
  val layoutMode: BookOverviewLayoutMode,
  val playButtonState: PlayButtonState?,
  val showAddBookHint: Boolean,
  val showSearchIcon: Boolean,
  val isLoading: Boolean,
  val searchQuery: String,
  val showStoragePermissionBugCard: Boolean,
  val showFolderPickerIcon: Boolean,
  val dialog: Dialog?,
  val selectedBookIds: Set<BookId> = emptySet(),
  val gridColumnCount: Int = 2,
  val sortOrder: BookSortOrder = BookSortOrder.Default,
  val selectedTab: OverviewTab = OverviewTab.Books,
  val queueBooks: List<BookOverviewItemViewState> = emptyList(),
  val queueCount: Int = 0,
  val currentBook: BookOverviewItemViewState? = null,
  val hideActiveBookInOverview: Boolean = true,
  val initialCategory: BookOverviewCategory? = null,
  val showReconnectFolders: Boolean = false,
  val libraryIds: Set<BookId> = books.values.flatMapTo(linkedSetOf()) { it.keys },
) {

  val inSelectionMode: Boolean = selectedBookIds.isNotEmpty()
  val allBookIds: Set<BookId> get() = if (selectedTab == OverviewTab.Queue) {
    queueBooks.map { it.id }.toSet()
  } else {
    libraryIds
  }

  companion object {
    val Loading = BookOverviewViewState(
      books = mapOf(),
      layoutMode = BookOverviewLayoutMode.List,
      playButtonState = null,
      showAddBookHint = false,
      showSearchIcon = false,
      isLoading = true,
      searchQuery = "",
      showStoragePermissionBugCard = false,
      showFolderPickerIcon = true,
      dialog = null,
      gridColumnCount = 2,
    )
  }

  enum class PlayButtonState {
    Playing,
    Paused,
  }

  enum class Dialog {
    FolderPickerMovedToSettings,
  }
}
