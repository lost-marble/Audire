package io.github.falseavarice.listenn.features.bookOverview.overview

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.falseavarice.listenn.core.common.AppInfoProvider
import io.github.falseavarice.listenn.core.common.DispatcherProvider
import io.github.falseavarice.listenn.core.common.MainScope
import io.github.falseavarice.listenn.core.data.Book
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.BookSortOrder
import io.github.falseavarice.listenn.core.data.GridMode
import io.github.falseavarice.listenn.core.data.KioskModeDemoData
import io.github.falseavarice.listenn.core.data.repo.BookQueueRepository
import io.github.falseavarice.listenn.core.data.repo.BookRepository
import io.github.falseavarice.listenn.core.data.store.BookSortOrderStore
import io.github.falseavarice.listenn.core.data.store.CompletionThresholdStore
import io.github.falseavarice.listenn.core.data.store.CurrentBookStore
import io.github.falseavarice.listenn.core.data.store.FolderPickerMovedDialogShownStore
import io.github.falseavarice.listenn.core.data.store.GridColumnCountStore
import io.github.falseavarice.listenn.core.data.store.GridModeStore
import io.github.falseavarice.listenn.core.data.store.HideActiveBookInOverviewStore
import io.github.falseavarice.listenn.core.data.store.LastSelectedCategoryStore
import io.github.falseavarice.listenn.core.data.store.RememberSelectedCategoryStore
import io.github.falseavarice.listenn.core.featureflag.ExperimentalPlaybackPersistenceQualifier
import io.github.falseavarice.listenn.core.featureflag.FeatureFlag
import io.github.falseavarice.listenn.core.featureflag.FolderPickerInSettingsFeatureFlagQualifier
import io.github.falseavarice.listenn.core.featureflag.KioskModeFeatureFlagQualifier
import io.github.falseavarice.listenn.core.playback.LivePlaybackState
import io.github.falseavarice.listenn.core.playback.PlayerController
import io.github.falseavarice.listenn.core.playback.overlay
import io.github.falseavarice.listenn.core.playback.playstate.PlayStateManager
import io.github.falseavarice.listenn.core.scanner.DeviceHasStoragePermissionBug
import io.github.falseavarice.listenn.core.scanner.MediaScanTrigger
import io.github.falseavarice.listenn.core.ui.GridCount
import io.github.falseavarice.listenn.features.bookOverview.di.BookOverviewScope
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.Navigator
import io.github.falseavarice.listenn.navigation.Origin
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Instant

@SingleIn(BookOverviewScope::class)
@Inject
class BookOverviewViewModel(
  private val repo: BookRepository,
  private val queueRepo: BookQueueRepository,
  private val mediaScanner: MediaScanTrigger,
  private val playStateManager: PlayStateManager,
  private val playerController: PlayerController,
  @CurrentBookStore
  private val currentBookStoreDataStore: DataStore<BookId?>,
  @FolderPickerMovedDialogShownStore
  private val folderPickerMovedDialogShownStore: DataStore<Boolean>,
  @GridModeStore
  private val gridModeStore: DataStore<GridMode>,
  @GridColumnCountStore
  private val gridColumnCountStore: DataStore<Int>,
  @BookSortOrderStore
  private val bookSortOrderStore: DataStore<BookSortOrder>,
  @RememberSelectedCategoryStore
  private val rememberSelectedCategoryStore: DataStore<Boolean>,
  @LastSelectedCategoryStore
  private val lastSelectedCategoryStore: DataStore<String?>,
  @CompletionThresholdStore
  private val completionThresholdStore: DataStore<Int>,
  @HideActiveBookInOverviewStore
  private val hideActiveBookInOverviewStore: DataStore<Boolean>,
  private val gridCount: GridCount,
  private val navigator: Navigator,
  private val appInfoProvider: AppInfoProvider,
  private val deviceHasStoragePermissionBug: DeviceHasStoragePermissionBug,
  @FolderPickerInSettingsFeatureFlagQualifier
  private val folderPickerInSettingsFeatureFlag: FeatureFlag<Boolean>,
  @ExperimentalPlaybackPersistenceQualifier
  private val experimentalPlaybackPersistenceFeatureFlag: FeatureFlag<Boolean>,
  @KioskModeFeatureFlagQualifier
  private val kioskModeFeatureFlag: FeatureFlag<Boolean>,
  dispatcherProvider: DispatcherProvider,
) {

  private val scope = MainScope(dispatcherProvider)
  private var query by mutableStateOf("")
  private var dialog by mutableStateOf<BookOverviewViewState.Dialog?>(null)
  private var selectedBookIds by mutableStateOf<Set<BookId>>(emptySet())
  private var selectedTab by mutableStateOf(OverviewTab.Books)

  private class LibraryInput(
    val books: List<Book>,
    val currentId: BookId?,
    val order: BookSortOrder,
    val threshold: Int,
    val queue: List<BookId>,
  )

  private class LibraryRows(
    val input: LibraryInput,
    val groups: Map<BookOverviewCategory, Map<BookId, State<BookOverviewItemViewState>>>,
    val current: Book?,
    val queued: List<BookOverviewItemViewState>,
    val queuedIndex: Int,
    val ids: Set<BookId>,
  )

  private var rows by mutableStateOf<LibraryRows?>(null)
  private val search = MutableStateFlow("")
  private val activeCategory = MutableStateFlow<Pair<BookId, BookOverviewCategory>?>(null)
  private var livePlayback by mutableStateOf<LivePlaybackState?>(null)
  private var gridMode by mutableStateOf<GridMode?>(null)
  private var gridColumnCount by mutableStateOf(2)
  private var scannerActive by mutableStateOf(false)
  private var folderPickerMovedDialogShown by mutableStateOf(false)

  init {
    scope.launch { gridModeStore.data.collect { gridMode = it } }
    scope.launch { gridColumnCountStore.data.collect { gridColumnCount = it } }
    scope.launch { mediaScanner.scannerActive.collect { scannerActive = it } }
    scope.launch { folderPickerMovedDialogShownStore.data.collect { folderPickerMovedDialogShown = it } }
    scope.launch {
      val inputs = combine(
        repo.flow(),
        currentBookStoreDataStore.data,
        bookSortOrderStore.data,
        completionThresholdStore.data,
        queueRepo.queueFlow,
      ) { books, currentId, order, threshold, queue ->
        LibraryInput(books, currentId, order, threshold, queue)
      }
      combine(inputs, search, activeCategory) { input, text, category -> Triple(input, text, category) }
        .conflate()
        .collect { (input, text, category) ->
          rows = withContext(dispatcherProvider.io) { buildRows(input, text, category) }
          // Bound the refresh rate during a scan. Conflation retains the final snapshot.
          if (scannerActive) delay(150)
        }
    }
  }

  private fun buildRows(
    input: LibraryInput,
    text: String,
    active: Pair<BookId, BookOverviewCategory>?,
  ): LibraryRows {
    val q = text.trim()
    val filtered = if (q.isEmpty()) input.books else input.books.filter { book ->
      val content = book.content
      content.name.contains(q, ignoreCase = true) ||
        content.author?.contains(q, ignoreCase = true) == true ||
        content.series?.contains(q, ignoreCase = true) == true ||
        content.narrator?.contains(q, ignoreCase = true) == true
    }
    val byId = filtered.associateBy { it.id }
    val current = input.currentId?.let { id -> byId[id] ?: input.books.firstOrNull { it.id == id } }
    val groups = filtered.groupBy { book ->
      active?.takeIf { it.first == book.id && book.id == input.currentId }?.second
        ?: book.categorizeByStatus(input.threshold)
    }.mapValues { (_, group) ->
      group.sortedWith(input.order).associate { book ->
        book.id to derivedStateOf {
          val live = if (book.id == input.currentId) livePlayback else null
          (live?.let { book.overlay(it) } ?: book).toItemViewState(input.threshold)
        }
      }
    }.toSortedMap()
    val queued = input.queue.mapNotNull { byId[it]?.toItemViewState(input.threshold) }
    return LibraryRows(
      input, groups, current, queued, queued.indexOfFirst { it.id == input.currentId },
      groups.values.flatMapTo(linkedSetOf()) { it.keys },
    )
  }

  fun close() {
    scope.cancel()
  }

  fun attach() {
    mediaScanner.scan()
  }

  @Composable
  internal fun state(): BookOverviewViewState {
    val kioskMode = kioskModeFeatureFlag.observedValue()
    if (kioskMode) return kioskModeState()

    val library = rows ?: return BookOverviewViewState.Loading
    val gridMode = this.gridMode ?: return BookOverviewViewState.Loading
    val playState by playStateManager.playStateFlow.collectAsState()
    val hasStoragePermissionBug by deviceHasStoragePermissionBug.hasBug.collectAsState()
    val hasUnavailableSources by mediaScanner.hasUnavailableSources.collectAsState()
    val noBooks = !scannerActive && library.input.books.isEmpty()
    val currentBookId = library.input.currentId

    val layoutMode = when (gridMode) {
      GridMode.LIST -> BookOverviewLayoutMode.List
      GridMode.GRID -> BookOverviewLayoutMode.Grid
      GridMode.FOLLOW_DEVICE -> if (gridCount.useGridAsDefault()) {
        BookOverviewLayoutMode.Grid
      } else {
        BookOverviewLayoutMode.List
      }
    }

    val useLivePosition = experimentalPlaybackPersistenceFeatureFlag.observedValue()
    LaunchedEffect(currentBookId, useLivePosition) {
      livePlayback = null
      if (currentBookId != null && useLivePosition) {
        playerController.livePlaybackStateFlow(currentBookId).collect { livePlayback = it }
      }
    }

    val rememberSelectedCategory = remember { rememberSelectedCategoryStore.data }
      .collectAsState(initial = false).value

    val lastSelectedCategoryName = remember { lastSelectedCategoryStore.data }
      .collectAsState(initial = null).value

    val initialCategory = remember(rememberSelectedCategory, lastSelectedCategoryName) {
      if (rememberSelectedCategory && lastSelectedCategoryName != null) {
        runCatching { BookOverviewCategory.valueOf(lastSelectedCategoryName) }.getOrNull()
      } else {
        null
      }
    }

    val hideActiveBookInOverview = remember { hideActiveBookInOverviewStore.data }
      .collectAsState(initial = true).value
    val threshold = library.input.threshold
    val live = livePlayback?.takeIf { it.bookId == currentBookId }
    val activeBook = library.current?.let { book -> live?.let { book.overlay(it) } ?: book }
    val category = activeBook?.categorizeByStatus(threshold)
    // A tick updates only the current item unless it crosses a category boundary.
    val storedCategory = remember(library) { library.current?.categorizeByStatus(threshold) }
    LaunchedEffect(currentBookId, category, storedCategory) {
      activeCategory.value = if (currentBookId != null && category != null && category != storedCategory) {
        currentBookId to category
      } else {
        null
      }
    }
    val activeItem = activeBook?.toItemViewState(threshold)
    val queueBooks = if (selectedTab == OverviewTab.Queue && library.queuedIndex >= 0 && activeItem != null) {
      library.queued.toMutableList().apply { this[library.queuedIndex] = activeItem }
    } else {
      library.queued
    }

    return BookOverviewViewState(
      layoutMode = layoutMode,
      gridColumnCount = gridColumnCount,
      sortOrder = library.input.order,
      selectedTab = selectedTab,
      queueBooks = queueBooks,
      queueCount = library.input.queue.size,
      currentBook = activeItem.takeUnless { category == BookOverviewCategory.COMPLETED },
      hideActiveBookInOverview = hideActiveBookInOverview,
      initialCategory = initialCategory,
      books = library.groups,
      libraryIds = library.ids,
      playButtonState = if (playState == PlayStateManager.PlayState.Playing) {
        BookOverviewViewState.PlayButtonState.Playing
      } else {
        BookOverviewViewState.PlayButtonState.Paused
      }.takeIf { currentBookId != null },
      showAddBookHint = noBooks && !hasStoragePermissionBug && !hasUnavailableSources,
      showReconnectFolders = hasUnavailableSources,
      showSearchIcon = library.input.books.isNotEmpty(),
      isLoading = scannerActive,
      searchQuery = query,
      showStoragePermissionBugCard = hasStoragePermissionBug,
      showFolderPickerIcon = !folderPickerInSettingsFeatureFlag.observedValue() &&
        !folderPickerMovedDialogShown &&
        appInfoProvider.installTime < FolderPickerMigrationInstallTimeCutoff,
      dialog = dialog,
      selectedBookIds = selectedBookIds,
    )
  }

  fun onTabSelected(tab: OverviewTab) {
    selectedTab = tab
    selectedBookIds = emptySet()
  }

  fun onDeleteSelectedFromQueue() {
    val selected = selectedBookIds
    if (selected.isNotEmpty()) {
      scope.launch {
        queueRepo.removeFromQueue(selected)
      }
      onClearSelection()
    }
  }

  fun onReorderQueue(bookIds: List<BookId>) {
    scope.launch {
      queueRepo.reorder(bookIds)
    }
  }

  fun onSortOrderChange(order: BookSortOrder) {
    scope.launch {
      bookSortOrderStore.updateData { order }
    }
  }

  fun onCategorySelected(category: BookOverviewCategory?) {
    scope.launch {
      lastSelectedCategoryStore.updateData { category?.name }
    }
  }

  fun onGridColumnCountChange(count: Int) {
    scope.launch {
      gridColumnCountStore.updateData { count.coerceIn(1, 3) }
    }
  }

  private fun kioskModeState(): BookOverviewViewState {
    val demoBooks = KioskModeDemoData.demoAudiobooks
    val filteredBooks = if (query.isNotBlank()) {
      val q = query.trim().lowercase()
      demoBooks.filter {
        it.title.lowercase().contains(q) || it.author.lowercase().contains(q)
      }
    } else {
      demoBooks
    }
    return BookOverviewViewState(
      layoutMode = BookOverviewLayoutMode.List,
      books = mapOf(
        BookOverviewCategory.OVERVIEW to filteredBooks.associate { book ->
          book.id to mutableStateOf(
            BookOverviewItemViewState(
              name = book.title,
              author = book.author,
              cover = book.coverUrl,
              progress = book.progress / 100F,
              id = book.id,
              remainingTime = book.remaining,
            ),
          )
        },
      ),
      playButtonState = BookOverviewViewState.PlayButtonState.Paused,
      showAddBookHint = false,
      showSearchIcon = true,
      isLoading = false,
      searchQuery = query,
      showStoragePermissionBugCard = false,
      showFolderPickerIcon = false,
      dialog = null,
      selectedBookIds = emptySet(),
    )
  }

  fun onSettingsClick() {
    navigator.goTo(Destination.Settings)
  }

  fun onAddAudiobook() {
    navigator.goTo(Destination.AddContent(Origin.Default))
  }

  fun onBookClick(id: BookId) {
    if (selectedBookIds.isNotEmpty()) {
      toggleSelection(id)
    } else {
      navigator.goTo(Destination.BookDetails(id))
    }
  }

  fun onBookLongClick(id: BookId) {
    toggleSelection(id)
  }

  private fun toggleSelection(id: BookId) {
    selectedBookIds = if (id in selectedBookIds) {
      selectedBookIds - id
    } else {
      selectedBookIds + id
    }
  }

  fun onSelectAllClick(allIds: Set<BookId>) {
    selectedBookIds = if (selectedBookIds.size == allIds.size && allIds.isNotEmpty()) {
      emptySet()
    } else {
      allIds
    }
  }

  fun onClearSelection() {
    selectedBookIds = emptySet()
  }

  fun onAddSelectedToQueue() {
    val selected = selectedBookIds.toList()
    if (selected.isNotEmpty()) {
      scope.launch {
        queueRepo.addToQueue(selected)
      }
      onClearSelection()
    }
  }

  fun onBookFolderClick() {
    dialog = BookOverviewViewState.Dialog.FolderPickerMovedToSettings
  }

  fun onReconnectFoldersClick() {
    navigator.goTo(Destination.FolderPicker)
  }

  fun onFolderPickerMovedDialogDismiss() {
    dialog = null
    scope.launch {
      folderPickerMovedDialogShownStore.updateData { true }
    }
  }

  fun onSearchQueryChange(query: String) {
    this.query = query
    search.value = query
  }

  fun playPause() {
    playerController.playPause()
  }

  fun onPermissionBugCardClick() {
    if (Build.VERSION.SDK_INT >= 30) {
      navigator.goTo(
        Destination.Activity(
          Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
            .setData("package:com.android.externalstorage".toUri()),
        ),
      )
    }
  }
}

private val FolderPickerMigrationInstallTimeCutoff = Instant.parse("2026-06-17T00:00:00Z")

@Composable
private fun FeatureFlag<Boolean>.observedValue(): Boolean {
  val initial = remember(this) { get() }
  return remember(this) { flow }.collectAsState(initial = null).value?.value ?: initial
}
