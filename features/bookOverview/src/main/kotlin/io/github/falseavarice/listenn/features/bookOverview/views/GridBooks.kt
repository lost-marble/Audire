package io.github.falseavarice.listenn.features.bookOverview.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.data.BookSortOrder
import io.github.falseavarice.listenn.core.ui.CoverAspectRatioCache
import io.github.falseavarice.listenn.core.ui.GlassDropdownMenu
import io.github.falseavarice.listenn.core.ui.coverGlassSurface
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons
import io.github.falseavarice.listenn.core.ui.sharedCoverElementModifier
import io.github.falseavarice.listenn.features.bookOverview.bottomSheet.BottomSheetItem
import io.github.falseavarice.listenn.features.bookOverview.overview.BookOverviewCategory
import io.github.falseavarice.listenn.features.bookOverview.overview.BookOverviewItemViewState
import io.github.falseavarice.listenn.features.bookOverview.overview.OverviewTab
import kotlin.math.roundToInt
import io.github.falseavarice.listenn.core.strings.R as StringsR
import io.github.falseavarice.listenn.core.ui.R as UiR

@Composable
internal fun GridBooks(
  books: Map<BookOverviewCategory, Map<BookId, State<BookOverviewItemViewState>>>,
  onBookClick: (BookId) -> Unit,
  modifier: Modifier = Modifier,
  gridColumnCount: Int = 2,
  onBookLongClick: (BookId) -> Unit = {},
  selectedBookIds: Set<BookId> = emptySet(),
  allBookIds: Set<BookId> = emptySet(),
  inSelectionMode: Boolean = false,
  onSelectAllClick: () -> Unit = {},
  onDeleteSelectedClick: () -> Unit = {},
  onBookMoreClick: (BookId) -> Unit = {},
  selectedBookId: BookId? = null,
  menuItems: List<BottomSheetItem> = emptyList(),
  onMenuItemClick: (BookId, BottomSheetItem) -> Unit = { _, _ -> },
  showPermissionBugCard: Boolean = false,
  onPermissionBugCardClick: () -> Unit = {},
  sortOrder: BookSortOrder = BookSortOrder.Default,
  onSortOrderChange: (BookSortOrder) -> Unit = {},
  selectedTab: OverviewTab = OverviewTab.Books,
  onTabSelect: (OverviewTab) -> Unit = {},
  queueCount: Int = 0,
  contentPadding: PaddingValues = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
  currentBook: BookOverviewItemViewState? = null,
  isPlaying: Boolean = false,
  onCurrentBookPlayPause: () -> Unit = {},
  hideActiveBookInOverview: Boolean = true,
  initialCategory: BookOverviewCategory? = null,
  onCategorySelect: (BookOverviewCategory?) -> Unit = {},
) {
  val gridState = rememberLazyGridState()
  var selectedCategory by rememberSaveable(initialCategory) { mutableStateOf(initialCategory) }

  val nowPlaying = currentBook?.takeIf { !inSelectionMode && it.id in allBookIds }
  val hiddenId = nowPlaying?.id?.takeIf { hideActiveBookInOverview }
  val visible = remember(books, hiddenId) { VisibleBooks(books, hiddenId) }
  val category = selectedCategory.takeUnless { inSelectionMode || allBookIds.size <= 1 }
  val displayBooks = remember(visible, category) { visible.items(category) }

  LaunchedEffect(selectedCategory) {
    gridState.scrollToItem(0)
  }
  LazyVerticalGrid(
    state = gridState,
    columns = GridCells.Fixed(gridColumnCount.coerceIn(1, 3)),
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    contentPadding = contentPadding,
  ) {
    if (showPermissionBugCard) {
      item(
        span = { GridItemSpan(maxLineSpan) },
      ) {
        PermissionBugCard(onPermissionBugCardClick)
      }
    }
    if (nowPlaying == null) {
      item(
        span = { GridItemSpan(maxLineSpan) },
        key = "overview_header",
        contentType = "header",
      ) {
        val allSelected = selectedBookIds.size == allBookIds.size && allBookIds.isNotEmpty()
        Header(
          modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 4.dp),
          category = BookOverviewCategory.OVERVIEW,
          selectedTab = selectedTab,
          onTabSelect = onTabSelect,
          queueCount = queueCount,
          inSelectionMode = inSelectionMode,
          selectedCount = selectedBookIds.size,
          allSelected = allSelected,
          onSelectAllClick = onSelectAllClick,
          onDeleteSelectedClick = onDeleteSelectedClick,
          sortOrder = sortOrder,
          onSortOrderChange = onSortOrderChange,
          showActions = true,
        )
      }
    } else {
      item(
        span = { GridItemSpan(maxLineSpan) },
        key = "overview_now_playing",
        contentType = "now_playing",
      ) {
        NowPlayingSection(
          book = nowPlaying,
          onClick = { onBookClick(nowPlaying.id) },
          isPlaying = isPlaying,
          onPlayPause = onCurrentBookPlayPause,
          modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp),
          actions = {
            HeaderActions(
              selectedTab = selectedTab,
              onTabSelect = onTabSelect,
              queueCount = queueCount,
              sortOrder = sortOrder,
              onSortOrderChange = onSortOrderChange,
            )
          },
        )
      }
    }

    if (!inSelectionMode && allBookIds.size > 1) {
      item(
        span = { GridItemSpan(maxLineSpan) },
        key = "status_filter_chips",
        contentType = "chips",
      ) {
        StatusFilterChips(
          selectedCategory = selectedCategory,
          onCategorySelect = { newCat ->
            selectedCategory = newCat
            onCategorySelect(newCat)
          },
          booksByCategory = visible.groups,
          totalCount = visible.count,
          modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 4.dp),
        )
      }
    }

    items(
      items = displayBooks,
      key = { (bookId, _) -> bookId.value },
      contentType = { "item" },
    ) { (_, bookState) ->
      GridBook(
        book = bookState.value,
        onBookClick = onBookClick,
        onBookLongClick = onBookLongClick,
        isSelected = bookState.value.id in selectedBookIds,
        inSelectionMode = inSelectionMode,
        onBookMoreClick = onBookMoreClick,
        selectedBookId = selectedBookId,
        menuItems = menuItems,
        onMenuItemClick = onMenuItemClick,
      )
    }
    item(
      span = { GridItemSpan(maxLineSpan) },
    ) {
      Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.systemBars))
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun GridBook(
  book: BookOverviewItemViewState,
  onBookClick: (BookId) -> Unit,
  modifier: Modifier = Modifier,
  onBookLongClick: (BookId) -> Unit = {},
  isSelected: Boolean = false,
  inSelectionMode: Boolean = false,
  onBookMoreClick: (BookId) -> Unit = {},
  selectedBookId: BookId? = null,
  menuItems: List<BottomSheetItem> = emptyList(),
  onMenuItemClick: (BookId, BottomSheetItem) -> Unit = { _, _ -> },
) {
  var menuExpanded by remember { mutableStateOf(false) }
  val cardShape = MaterialTheme.shapes.medium
  Column(
    modifier = modifier
      .fillMaxWidth()
      .coverGlassSurface(cover = book.cover, shape = cardShape, selected = isSelected)
      .combinedClickable(
        onClick = {
          onBookClick(book.id)
        },
        onLongClick = { onBookLongClick(book.id) },
      )
      .padding(8.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = book.author ?: "",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        minLines = 1,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(Modifier.height(1.dp))

      Text(
        text = book.name,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        minLines = 1,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Spacer(Modifier.height(4.dp))

    Surface(
      shape = MaterialTheme.shapes.small,
      shadowElevation = 3.dp,
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1f),
      color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
          modifier = Modifier
            .fillMaxSize()
            .clip(MaterialTheme.shapes.small)
            .sharedCoverElementModifier(book.id),
          contentScale = ContentScale.Crop,
          model = book.cover,
          onSuccess = { state ->
            val drawable = state.result.drawable
            if (drawable.intrinsicWidth > 0 && drawable.intrinsicHeight > 0) {
              CoverAspectRatioCache.put(book.cover, drawable.intrinsicWidth.toFloat() / drawable.intrinsicHeight.toFloat())
            }
          },
          placeholder = painterResource(id = UiR.drawable.album_art),
          error = painterResource(id = UiR.drawable.album_art),
          contentDescription = null,
        )

        if (book.progress == 0f) {
          NewBadge(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(4.5.dp),
          )
        }

        if (isSelected) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
          )
        }
      }
    }

    if (book.progress > 0f) {
      Spacer(Modifier.height(6.dp))
      BookProgressIndicator(
        progress = book.progress,
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp),
      )
    }

    Spacer(Modifier.height(4.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = book.remainingTime,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false),
      )

      Row(
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${(book.progress * 100).toInt()}%",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )

        Box {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .padding(start = 6.dp)
              .clip(MaterialTheme.shapes.extraSmall)
              .clickable {
                onBookMoreClick(book.id)
                menuExpanded = true
              }
              .padding(vertical = 2.dp),
          ) {
            Box(
              modifier = Modifier
                .width(7.dp)
                .height(18.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = ListennIcons.MoreVert,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.requiredSize(20.dp),
              )
            }
          }

          GlassDropdownMenu(
            expanded = menuExpanded && selectedBookId == book.id && menuItems.isNotEmpty(),
            onDismissRequest = { menuExpanded = false },
          ) {
            menuItems.forEach { item ->
              DropdownMenuItem(
                text = { Text(stringResource(item.titleRes)) },
                leadingIcon = {
                  Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                  )
                },
                onClick = {
                  menuExpanded = false
                  onMenuItemClick(book.id, item)
                },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun gridColumnCount(): Int {
  val displayMetrics = LocalResources.current.displayMetrics
  val widthPx = displayMetrics.widthPixels.toFloat()
  val desiredPx = with(LocalDensity.current) {
    130.dp.toPx()
  }
  val columns = (widthPx / desiredPx).roundToInt()
  return columns.coerceAtLeast(2)
}

@Composable
@Preview(widthDp = 200)
private fun GridBookPreviewWithProgress() {
  GridBook(
    book = BookOverviewPreviewParameterProvider().book().copy(progress = 0.66f),
    onBookClick = {},
  )
}

@Composable
@Preview(widthDp = 200)
private fun GridBookPreviewWithoutProgress() {
  GridBook(
    book = BookOverviewPreviewParameterProvider().book().copy(progress = 0f),
    onBookClick = {},
  )
}
