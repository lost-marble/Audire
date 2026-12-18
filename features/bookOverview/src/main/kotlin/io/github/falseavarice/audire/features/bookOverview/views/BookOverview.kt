package io.github.falseavarice.audire.features.bookOverview.views

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.RetainedEffect
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import io.github.falseavarice.audire.core.common.rootGraphAs
import io.github.falseavarice.audire.core.data.BookId
import io.github.falseavarice.audire.core.data.BookSortOrder
import io.github.falseavarice.audire.core.ui.AudireTheme
import io.github.falseavarice.audire.core.ui.GlassActionButton
import io.github.falseavarice.audire.core.ui.GlassAlertDialog
import io.github.falseavarice.audire.core.ui.GlassFeatureIcon
import io.github.falseavarice.audire.core.ui.GlassScaffold
import io.github.falseavarice.audire.core.ui.SetupHeading
import io.github.falseavarice.audire.core.ui.glassSurface
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.features.bookOverview.bottomSheet.BottomSheetItem
import io.github.falseavarice.audire.features.bookOverview.deleteBook.DeleteBookDialog
import io.github.falseavarice.audire.features.bookOverview.di.BookOverviewGraph
import io.github.falseavarice.audire.features.bookOverview.editTitle.EditBookTitleDialog
import io.github.falseavarice.audire.features.bookOverview.overview.BookOverviewCategory
import io.github.falseavarice.audire.features.bookOverview.overview.BookOverviewItemViewState
import io.github.falseavarice.audire.features.bookOverview.overview.BookOverviewLayoutMode
import io.github.falseavarice.audire.features.bookOverview.overview.BookOverviewViewState
import io.github.falseavarice.audire.features.bookOverview.overview.OverviewTab
import io.github.falseavarice.audire.features.bookOverview.views.topbar.BookOverviewTopBar
import io.github.falseavarice.audire.navigation.Destination
import io.github.falseavarice.audire.navigation.NavEntryProvider
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.uuid.Uuid
import io.github.falseavarice.audire.core.strings.R as StringsR

@ContributesTo(AppScope::class)
interface BookOverviewProvider {

  @Provides
  @IntoSet
  fun bookOverviewNavEntryProvider(): NavEntryProvider<*> = NavEntryProvider<Destination.BookOverview> { key ->
    NavEntry(key) {
      BookOverviewScreen()
    }
  }
}

@Composable
fun BookOverviewScreen(modifier: Modifier = Modifier) {
  val bookGraph = retain<BookOverviewGraph> {
    rootGraphAs<BookOverviewGraph.Factory.Provider>()
      .bookOverviewGraphProviderFactory.create()
  }
  val bookOverviewViewModel = bookGraph.bookOverviewViewModel
  val editBookTitleViewModel = bookGraph.editBookTitleViewModel
  val bottomSheetViewModel = bookGraph.bottomSheetViewModel
  val deleteBookViewModel = bookGraph.deleteBookViewModel
  val fileCoverViewModel = bookGraph.fileCoverViewModel

  RetainedEffect(bookOverviewViewModel) {
    onRetire(bookOverviewViewModel::close)
  }
  LaunchedEffect(Unit) {
    bookOverviewViewModel.attach()
  }
  val viewState = bookOverviewViewModel.state()

  BackHandler(enabled = viewState.inSelectionMode) {
    bookOverviewViewModel.onClearSelection()
  }

  BackHandler(enabled = !viewState.inSelectionMode && viewState.selectedTab == OverviewTab.Queue) {
    bookOverviewViewModel.onTabSelected(OverviewTab.Books)
  }

  BackHandler(enabled = !viewState.inSelectionMode && viewState.selectedTab == OverviewTab.Books && viewState.searchQuery.isNotEmpty()) {
    bookOverviewViewModel.onSearchQueryChange("")
  }

  val getContentLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent(),
    onResult = { uri ->
      if (uri != null) {
        fileCoverViewModel.onImagePicked(uri)
      }
    },
  )

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val queueSnackbarOne = stringResource(StringsR.string.queue_added_snackbar_one)
  val queueSnackbarMany = stringResource(StringsR.string.queue_added_snackbar_many)
  val queueTitle = stringResource(StringsR.string.queue_title)

  BookOverview(
    viewState = viewState,
    onSettingsClick = bookOverviewViewModel::onSettingsClick,
    onBookClick = bookOverviewViewModel::onBookClick,
    onCurrentBookPlayPause = bookOverviewViewModel::playPause,
    onAddAudiobook = bookOverviewViewModel::onAddAudiobook,
    onBookLongClick = bookOverviewViewModel::onBookLongClick,
    onClearSelection = bookOverviewViewModel::onClearSelection,
    onSelectAllClick = { bookOverviewViewModel.onSelectAllClick(viewState.allBookIds) },
    onDeleteSelectedClick = {
      if (viewState.selectedTab == OverviewTab.Queue) {
        bookOverviewViewModel.onDeleteSelectedFromQueue()
      } else {
        deleteBookViewModel.onDeleteMultiple(
          bookIds = viewState.selectedBookIds,
          onDeleted = bookOverviewViewModel::onClearSelection,
        )
      }
    },
    onAddToQueueClick = {
      val count = viewState.selectedBookIds.size
      bookOverviewViewModel.onAddSelectedToQueue()
      val message = if (count == 1) {
        queueSnackbarOne
      } else {
        java.lang.String.format(queueSnackbarMany, count)
      }
      scope.launch {
        val result = snackbarHostState.showSnackbar(
          message = message,
          actionLabel = queueTitle,
          duration = SnackbarDuration.Short,
        )
        if (result == SnackbarResult.ActionPerformed) {
          bookOverviewViewModel.onTabSelected(OverviewTab.Queue)
        }
      }
    },
    onTabSelect = bookOverviewViewModel::onTabSelected,
    onReorderQueue = bookOverviewViewModel::onReorderQueue,
    onBookMoreClick = bottomSheetViewModel::bookSelected,
    selectedBookId = bottomSheetViewModel.selectedBookId,
    menuItems = bottomSheetViewModel.state.value.items,
    onMenuItemClick = { bookId, item ->
      if (item == BottomSheetItem.FileCover) {
        getContentLauncher.launch("image/*")
      }
      bottomSheetViewModel.onItemClick(item)
    },
    onBookFolderClick = bookOverviewViewModel::onBookFolderClick,
    onReconnectFoldersClick = bookOverviewViewModel::onReconnectFoldersClick,
    onFolderPickerMovedDialogDismiss = bookOverviewViewModel::onFolderPickerMovedDialogDismiss,
    onSearchQueryChange = bookOverviewViewModel::onSearchQueryChange,
    onPermissionBugCardClick = bookOverviewViewModel::onPermissionBugCardClick,
    onGridColumnCountChange = bookOverviewViewModel::onGridColumnCountChange,
    onSortOrderChange = bookOverviewViewModel::onSortOrderChange,
    onCategorySelect = bookOverviewViewModel::onCategorySelected,
    modifier = modifier,
    snackbarHostState = snackbarHostState,
  )
  val deleteBookViewState = deleteBookViewModel.state.value
  if (deleteBookViewState != null) {
    DeleteBookDialog(
      viewState = deleteBookViewState,
      onDismiss = deleteBookViewModel::onDismiss,
      onConfirmDeletion = deleteBookViewModel::onConfirmDeletion,
    )
  }

  val editBookTitleState = editBookTitleViewModel.state.value
  if (editBookTitleState != null) {
    EditBookTitleDialog(
      onDismissEditTitleClick = editBookTitleViewModel::onDismissEditTitle,
      onConfirmEditTitle = editBookTitleViewModel::onConfirmEditTitle,
      viewState = editBookTitleState,
      onUpdateEditTitle = editBookTitleViewModel::onUpdateEditTitle,
    )
  }
}

@Composable
internal fun BookOverview(
  viewState: BookOverviewViewState,
  onSettingsClick: () -> Unit,
  onBookClick: (BookId) -> Unit,
  onBookLongClick: (BookId) -> Unit,
  onClearSelection: () -> Unit,
  onSelectAllClick: () -> Unit,
  onDeleteSelectedClick: () -> Unit,
  onBookMoreClick: (BookId) -> Unit,
  selectedBookId: BookId?,
  menuItems: List<BottomSheetItem>,
  onMenuItemClick: (BookId, BottomSheetItem) -> Unit,
  onBookFolderClick: () -> Unit,
  onFolderPickerMovedDialogDismiss: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onPermissionBugCardClick: () -> Unit,
  modifier: Modifier = Modifier,
  onAddToQueueClick: () -> Unit = {},
  onTabSelect: (OverviewTab) -> Unit = {},
  onReorderQueue: (List<BookId>) -> Unit = {},
  onCurrentBookPlayPause: () -> Unit = {},
  onAddAudiobook: () -> Unit = {},
  onReconnectFoldersClick: () -> Unit = {},
  snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
  onGridColumnCountChange: (Int) -> Unit = {},
  onSortOrderChange: (BookSortOrder) -> Unit = {},
  onCategorySelect: (io.github.falseavarice.audire.features.bookOverview.overview.BookOverviewCategory?) -> Unit = {},
) {
  val density = LocalDensity.current
  val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val initialTopBarHeightDp = statusBarTop + 72.dp

  var topBarHeightPx by remember { mutableFloatStateOf(0f) }
  var topBarOffsetHeightPx by remember { mutableFloatStateOf(0f) }

  val topBarHeightDp = remember(topBarHeightPx, density) {
    if (topBarHeightPx > 0f) with(density) { topBarHeightPx.toDp() } else initialTopBarHeightDp
  }

  val pinSearch = viewState.searchQuery.isNotEmpty() || viewState.inSelectionMode || viewState.showAddBookHint
  val nestedScrollConnection = remember(pinSearch, density, initialTopBarHeightDp) {
    object : NestedScrollConnection {
      override fun onPreScroll(
        available: Offset,
        source: NestedScrollSource,
      ): Offset {
        val delta = available.y
        val maxOffset = if (topBarHeightPx > 0f) topBarHeightPx else with(density) { initialTopBarHeightDp.toPx() }
        // Quick-return when pulling down: reveal top bar simultaneously with list scroll
        if (delta > 0f && maxOffset > 0f && topBarOffsetHeightPx < 0f) {
          topBarOffsetHeightPx = (topBarOffsetHeightPx + delta).coerceIn(-maxOffset, 0f)
        }
        return Offset.Zero
      }

      override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
      ): Offset {
        val maxOffset = if (topBarHeightPx > 0f) topBarHeightPx else with(density) { initialTopBarHeightDp.toPx() }
        // Only hide top bar when the list actually scrolled up (has content to scroll)
        if (!pinSearch && consumed.y < 0f && maxOffset > 0f) {
          topBarOffsetHeightPx = (topBarOffsetHeightPx + consumed.y).coerceIn(-maxOffset, 0f)
        }
        return Offset.Zero
      }
    }
  }

  LaunchedEffect(viewState.searchQuery.isNotEmpty(), viewState.inSelectionMode, viewState.selectedTab) {
    if (viewState.searchQuery.isNotEmpty() || viewState.inSelectionMode || viewState.selectedTab == OverviewTab.Queue) {
      topBarOffsetHeightPx = 0f
    }
  }

  GlassScaffold(
    modifier = modifier,
    snackbarHost = {
      SnackbarHost(snackbarHostState) { data ->
        Snackbar(
          snackbarData = data,
          containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
          contentColor = MaterialTheme.colorScheme.onSurface,
          actionColor = MaterialTheme.colorScheme.primary,
        )
      }
    },
    bottomBar = {
      if (viewState.inSelectionMode && viewState.selectedTab == OverviewTab.Books) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .glassSurface(opacity = 0.94f, elevation = 5.dp)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
          Button(
            onClick = onAddToQueueClick,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(
              imageVector = AudireIcons.PlaylistAdd,
              contentDescription = null,
              modifier = Modifier.padding(end = 8.dp),
            )
            Text(text = stringResource(StringsR.string.queue_action_add_to_queue))
          }
        }
      } else {
        Spacer(
          Modifier
            .fillMaxWidth()
            .windowInsetsBottomHeight(WindowInsets.navigationBars),
        )
      }
    },
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
  ) { contentPadding ->
    Box(
      Modifier
        .fillMaxSize()
        .padding(contentPadding)
        .consumeWindowInsets(contentPadding),
    ) {
      @Composable
      fun TopBarContent() {
        BookOverviewTopBar(
          onAddAudiobook = onAddAudiobook,
          viewState = viewState,
          onBookFolderClick = onBookFolderClick,
          onSettingsClick = onSettingsClick,
          onQueryChange = onSearchQueryChange,
          onGridColumnCountChange = onGridColumnCountChange,
        )
      }

      val hasBooks = if (viewState.selectedTab == OverviewTab.Queue) {
        viewState.queueBooks.isNotEmpty()
      } else {
        viewState.books.values.any { it.isNotEmpty() }
      }
      Box(
        modifier = Modifier
          .fillMaxSize()
          .nestedScroll(nestedScrollConnection),
      ) {
        val listContentPadding = PaddingValues(
          top = topBarHeightDp + 4.dp,
          start = 12.dp,
          end = 12.dp,
          bottom = 44.dp,
        )
        val noResults = !hasBooks && viewState.searchQuery.isNotBlank()
        val emptyLibrary = viewState.selectedTab == OverviewTab.Books && viewState.showAddBookHint && !hasBooks
        if (noResults || emptyLibrary) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(listContentPadding)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
          ) {
            if (noResults) {
              val focusManager = LocalFocusManager.current
              GlassFeatureIcon(AudireIcons.Search)
              Text(
                text = stringResource(StringsR.string.search_no_results, viewState.searchQuery),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
              )
              TextButton(
                onClick = {
                  onSearchQueryChange("")
                  focusManager.clearFocus()
                },
              ) {
                Text(stringResource(StringsR.string.library_search_clear))
              }
            } else {
              SetupHeading(
                icon = AudireIcons.LibraryBooks,
                title = stringResource(StringsR.string.library_empty_title),
                description = stringResource(StringsR.string.library_empty_add_first_book),
              )
              GlassActionButton(onClick = onAddAudiobook) {
                Text(stringResource(StringsR.string.library_empty_add_audiobook))
              }
            }
          }
        } else if (viewState.selectedTab == OverviewTab.Queue) {
          QueueBooksList(
            books = viewState.queueBooks,
            onBookClick = onBookClick,
            onBookLongClick = onBookLongClick,
            selectedBookIds = viewState.selectedBookIds,
            inSelectionMode = viewState.inSelectionMode,
            selectedTab = viewState.selectedTab,
            onTabSelect = onTabSelect,
            queueCount = viewState.queueCount,
            allBookIds = viewState.allBookIds,
            onSelectAllClick = onSelectAllClick,
            onDeleteSelectedClick = onDeleteSelectedClick,
            onReorderQueue = onReorderQueue,
            contentPadding = listContentPadding,
            isSearching = viewState.searchQuery.isNotBlank(),
            currentBook = viewState.currentBook,
            isPlaying = viewState.playButtonState == BookOverviewViewState.PlayButtonState.Playing,
            onCurrentBookPlayPause = onCurrentBookPlayPause,
          )
        } else {
          when (viewState.layoutMode) {
            BookOverviewLayoutMode.List -> {
              ListBooks(
                books = viewState.books,
                onBookClick = onBookClick,
                onBookLongClick = onBookLongClick,
                selectedBookIds = viewState.selectedBookIds,
                allBookIds = viewState.allBookIds,
                inSelectionMode = viewState.inSelectionMode,
                onSelectAllClick = onSelectAllClick,
                onDeleteSelectedClick = onDeleteSelectedClick,
                onBookMoreClick = onBookMoreClick,
                selectedBookId = selectedBookId,
                menuItems = menuItems,
                onMenuItemClick = onMenuItemClick,
                showPermissionBugCard = viewState.showStoragePermissionBugCard,
                onPermissionBugCardClick = onPermissionBugCardClick,
                sortOrder = viewState.sortOrder,
                onSortOrderChange = onSortOrderChange,
                hideActiveBookInOverview = viewState.hideActiveBookInOverview,
                initialCategory = viewState.initialCategory,
                onCategorySelect = onCategorySelect,
                selectedTab = viewState.selectedTab,
                onTabSelect = onTabSelect,
                queueCount = viewState.queueCount,
                contentPadding = listContentPadding,
                currentBook = viewState.currentBook,
                isPlaying = viewState.playButtonState == BookOverviewViewState.PlayButtonState.Playing,
                onCurrentBookPlayPause = onCurrentBookPlayPause,
              )
            }
            BookOverviewLayoutMode.Grid -> {
              GridBooks(
                books = viewState.books,
                gridColumnCount = viewState.gridColumnCount,
                onBookClick = onBookClick,
                onBookLongClick = onBookLongClick,
                selectedBookIds = viewState.selectedBookIds,
                allBookIds = viewState.allBookIds,
                inSelectionMode = viewState.inSelectionMode,
                onSelectAllClick = onSelectAllClick,
                onDeleteSelectedClick = onDeleteSelectedClick,
                onBookMoreClick = onBookMoreClick,
                selectedBookId = selectedBookId,
                menuItems = menuItems,
                onMenuItemClick = onMenuItemClick,
                showPermissionBugCard = viewState.showStoragePermissionBugCard,
                onPermissionBugCardClick = onPermissionBugCardClick,
                sortOrder = viewState.sortOrder,
                onSortOrderChange = onSortOrderChange,
                hideActiveBookInOverview = viewState.hideActiveBookInOverview,
                initialCategory = viewState.initialCategory,
                onCategorySelect = onCategorySelect,
                selectedTab = viewState.selectedTab,
                onTabSelect = onTabSelect,
                queueCount = viewState.queueCount,
                contentPadding = listContentPadding,
                currentBook = viewState.currentBook,
                isPlaying = viewState.playButtonState == BookOverviewViewState.PlayButtonState.Playing,
                onCurrentBookPlayPause = onCurrentBookPlayPause,
              )
            }
          }
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter)
            .offset { IntOffset(0, topBarOffsetHeightPx.roundToInt()) }
            .onSizeChanged { topBarHeightPx = it.height.toFloat() },
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            TopBarContent()
            if (viewState.showReconnectFolders && viewState.selectedTab == OverviewTab.Books &&
              viewState.searchQuery.isBlank() && !viewState.inSelectionMode
            ) {
              TextButton(
                onClick = onReconnectFoldersClick,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 4.dp)
                  .glassSurface(opacity = 0.94f),
              ) {
                Text(stringResource(StringsR.string.library_folders_reconnect_action))
              }
            }
          }
        }

        Spacer(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter)
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(
              Brush.verticalGradient(
                listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background.copy(alpha = 0.92f)),
              ),
            ),
        )
      }
    }
  }
  Dialog(
    dialog = viewState.dialog,
    onFolderPickerMovedDialogDismiss = onFolderPickerMovedDialogDismiss,
  )
}

@Composable
private fun Dialog(
  dialog: BookOverviewViewState.Dialog?,
  onFolderPickerMovedDialogDismiss: () -> Unit,
) {
  when (dialog) {
    BookOverviewViewState.Dialog.FolderPickerMovedToSettings -> {
      GlassAlertDialog(
        onDismissRequest = onFolderPickerMovedDialogDismiss,
        icon = {
          Row {
            Icon(imageVector = AudireIcons.ArrowForward, contentDescription = null)
            Icon(imageVector = AudireIcons.Settings, contentDescription = null)
            Icon(imageVector = AudireIcons.ArrowBack, contentDescription = null)
          }
        },
        title = {
          Text(stringResource(StringsR.string.library_folders_moved_dialog_title))
        },
        text = {
          Text(stringResource(StringsR.string.library_folders_moved_dialog_message))
        },
        confirmButton = {
          TextButton(onClick = onFolderPickerMovedDialogDismiss) {
            Text(stringResource(StringsR.string.common_dialog_ok))
          }
        },
      )
    }
    null -> Unit
  }
}

@Suppress("ktlint:compose:preview-public-check")
@Preview
@Composable
fun BookOverviewPreview(
  @PreviewParameter(BookOverviewPreviewParameterProvider::class)
  viewState: BookOverviewViewState,
) {
  AudireTheme {
    BookOverview(
      viewState = viewState,
      onSettingsClick = {},
      onBookClick = {},
      onBookLongClick = {},
      onClearSelection = {},
      onSelectAllClick = {},
      onDeleteSelectedClick = {},
      onBookMoreClick = {},
      selectedBookId = null,
      menuItems = emptyList(),
      onMenuItemClick = { _, _ -> },
      onBookFolderClick = {},
      onFolderPickerMovedDialogDismiss = {},
      onSearchQueryChange = {},
      onPermissionBugCardClick = {},
    )
  }
}

internal class BookOverviewPreviewParameterProvider : PreviewParameterProvider<BookOverviewViewState> {

  fun book(): BookOverviewItemViewState {
    return BookOverviewItemViewState(
      name = "Book",
      author = "Author",
      cover = null,
      progress = 0.8F,
      id = BookId(Uuid.random().toString()),
      remainingTime = "01:04",
    )
  }

  override val values = sequenceOf(
    BookOverviewViewState(
      books = mapOf(
        BookOverviewCategory.OVERVIEW to buildMap {
          repeat(10) {
            put(
              BookId(Uuid.random().toString()),
              mutableStateOf(book()),
            )
          }
        },
      ),
      layoutMode = BookOverviewLayoutMode.List,
      playButtonState = BookOverviewViewState.PlayButtonState.Paused,
      showAddBookHint = false,
      showSearchIcon = true,
      isLoading = true,
      searchQuery = "",
      showStoragePermissionBugCard = false,
      showFolderPickerIcon = true,
      dialog = null,
    ),
  )
}
