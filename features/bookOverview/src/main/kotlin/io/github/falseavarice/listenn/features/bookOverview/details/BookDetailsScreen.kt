package io.github.falseavarice.listenn.features.bookOverview.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.retain.RetainedEffect
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import coil.compose.AsyncImage
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import io.github.falseavarice.listenn.core.common.rootGraphAs
import io.github.falseavarice.listenn.core.data.BookContent
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.ui.GlassScaffold
import io.github.falseavarice.listenn.core.ui.GlassTopBar
import io.github.falseavarice.listenn.core.ui.coverGlassSurface
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.NavEntryProvider
import io.github.falseavarice.listenn.core.strings.R as StringsR

@ContributesTo(AppScope::class)
interface BookDetailsProvider {

  @Provides
  @IntoSet
  fun bookDetailsNavEntryProvider(): NavEntryProvider<*> = NavEntryProvider<Destination.BookDetails> { key ->
    NavEntry(key) {
      BookDetailsScreen(key.bookId)
    }
  }
}

@Composable
internal fun BookDetailsScreen(bookId: BookId) {
  val viewModel = retain(bookId.value) {
    rootGraphAs<BookDetailsViewModel.Factory.Provider>()
      .bookDetailsViewModelFactory
      .create(bookId)
  }
  RetainedEffect(viewModel) {
    onRetire(viewModel::close)
  }
  val state by viewModel.state.collectAsState()

  GlassScaffold(
    topBar = {
      GlassTopBar(
        title = { Text(stringResource(StringsR.string.book_details_title)) },
        navigationIcon = {
          IconButton(onClick = viewModel::onBackClick) {
            Icon(
              imageVector = ListennIcons.ArrowBack,
              contentDescription = stringResource(StringsR.string.common_action_close),
            )
          }
        },
        actions = {
          IconButton(
            onClick = viewModel::onPlayClick,
            enabled = state is BookDetailsViewModel.BookDetailsViewState.Content,
          ) {
            Icon(
              imageVector = ListennIcons.PlayArrow,
              contentDescription = stringResource(StringsR.string.book_details_play),
            )
          }
        },
      )
    },
  ) { innerPadding ->
    when (val currentState = state) {
      BookDetailsViewModel.BookDetailsViewState.Loading -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator()
        }
      }
      BookDetailsViewModel.BookDetailsViewState.NotFound -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
          contentAlignment = Alignment.Center,
        ) {
          Text(stringResource(StringsR.string.book_details_not_found))
        }
      }
      is BookDetailsViewModel.BookDetailsViewState.Content -> {
        BookDetailsContent(
          book = currentState.book,
          isLoading = currentState.isLoading,
          hasError = currentState.hasError,
          onRetry = viewModel::onRetry,
          onSourceClick = viewModel::onSourceClick,
          modifier = Modifier.padding(innerPadding),
        )
      }
    }
  }
}

@Composable
private fun BookDetailsContent(
  book: BookContent,
  isLoading: Boolean,
  hasError: Boolean,
  onRetry: () -> Unit,
  onSourceClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 24.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (book.coverUrl != null) {
      AsyncImage(
        model = book.coverUrl,
        contentDescription = book.name,
        modifier = Modifier
          .size(180.dp)
          .align(Alignment.CenterHorizontally)
          .shadow(10.dp, MaterialTheme.shapes.large)
          .clip(MaterialTheme.shapes.large),
      )
    }

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .coverGlassSurface(cover = book.coverUrl, shape = MaterialTheme.shapes.large)
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = book.name,
        style = MaterialTheme.typography.headlineMedium,
      )
      book.byline()?.let { byline ->
        Text(
          text = byline,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(Modifier.height(8.dp))
      Text(
        text = stringResource(StringsR.string.book_details_synopsis),
        style = MaterialTheme.typography.titleLarge,
      )
      val synopsis = book.synopsis
      when {
        synopsis != null -> {
          Text(
            text = synopsis,
            style = MaterialTheme.typography.bodyLarge,
          )
          if (isLoading) {
            CircularProgressIndicator(Modifier.size(20.dp))
          }
          if (hasError) {
            Text(
              text = stringResource(StringsR.string.book_details_lookup_failed),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.error,
            )
            TextButton(onClick = onRetry) {
              Text(stringResource(StringsR.string.common_error_generic_retry))
            }
          }
        }
        isLoading -> {
          CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
          Text(
            text = stringResource(StringsR.string.book_details_loading),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        hasError -> {
          Text(
            text = stringResource(StringsR.string.book_details_lookup_failed),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
          )
          TextButton(onClick = onRetry) {
            Text(stringResource(StringsR.string.common_error_generic_retry))
          }
        }
        else -> {
          Text(
            text = stringResource(StringsR.string.book_details_no_synopsis),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          TextButton(onClick = onRetry) {
            Text(stringResource(StringsR.string.book_details_retry_lookup))
          }
        }
      }

      if (book.series?.isNotBlank() == true || book.openLibrarySeriesKey != null) {
        Spacer(Modifier.height(8.dp))
        HorizontalDivider()
        Text(
          text = stringResource(StringsR.string.book_details_next_in_series),
          style = MaterialTheme.typography.titleLarge,
        )
        val nextSeriesTitle = book.nextSeriesTitle
        when {
          nextSeriesTitle != null -> {
            Text(
              text = nextSeriesTitle,
              style = MaterialTheme.typography.bodyLarge,
            )
          }
          isLoading -> {
            Text(
              text = stringResource(StringsR.string.book_details_loading),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          hasError -> {
            Text(
              text = stringResource(StringsR.string.book_details_lookup_failed),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.error,
            )
          }
          else -> {
            Text(
              text = stringResource(StringsR.string.book_details_no_next_title),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      book.openLibraryWorkKey?.let { workKey ->
        TextButton(
          onClick = { onSourceClick(workKey) },
          modifier = Modifier.align(Alignment.Start),
        ) {
          Text(stringResource(StringsR.string.book_details_open_library_source))
        }
      }
    }
  }
}

@Composable
private fun BookContent.byline(): String? {
  val authorName = author?.takeIf(String::isNotBlank)
  val narratorName = narrator?.takeIf(String::isNotBlank)
  return when {
    authorName != null && narratorName != null -> stringResource(
      StringsR.string.book_details_byline_both,
      authorName,
      narratorName,
    )
    authorName != null -> stringResource(StringsR.string.book_details_by, authorName)
    narratorName != null -> stringResource(StringsR.string.book_details_narrated_by, narratorName)
    else -> null
  }
}
