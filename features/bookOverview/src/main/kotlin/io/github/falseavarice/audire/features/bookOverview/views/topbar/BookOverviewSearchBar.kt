package io.github.falseavarice.audire.features.bookOverview.views.topbar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.falseavarice.audire.core.strings.R
import io.github.falseavarice.audire.core.ui.GlassSearchBar
import io.github.falseavarice.audire.core.ui.icons.AudireIcons

@Suppress("DEPRECATION")
@Composable
internal fun ColumnScope.BookOverviewSearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
  onBookFolderClick: () -> Unit,
  onSettingsClick: () -> Unit,
  onAddAudiobook: (() -> Unit)?,
  showFolderPickerIcon: Boolean,
  showGridColumnsIcon: Boolean = false,
  gridColumnCount: Int = 2,
  onGridColumnCountChange: (Int) -> Unit = {},
  horizontalPadding: Dp = 16.dp,
) {
  val focusManager = LocalFocusManager.current
  var focused by remember { mutableStateOf(false) }
  GlassSearchBar(
    inputField = {
      SearchBarDefaults.InputField(
        modifier = Modifier.onFocusChanged { focused = it.hasFocus },
        query = query,
        onQueryChange = onQueryChange,
        onSearch = { focusManager.clearFocus() },
        expanded = false,
        onExpandedChange = {},
        placeholder = {
          Text(stringResource(R.string.library_search_hint), maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        leadingIcon = {
          Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            Icon(
              imageVector = AudireIcons.Search,
              contentDescription = null,
            )
          }
        },
        trailingIcon = {
          if (focused || query.isNotEmpty()) {
            IconButton(
              onClick = {
                onQueryChange("")
                focusManager.clearFocus()
              },
            ) {
              Icon(
                imageVector = AudireIcons.Close,
                contentDescription = stringResource(if (query.isEmpty()) R.string.common_action_close else R.string.library_search_clear),
              )
            }
          } else {
            TopBarTrailingIcon(
              onAddAudiobook = onAddAudiobook,
              showFolderPickerIcon = showFolderPickerIcon,
              showGridColumnsIcon = showGridColumnsIcon,
              gridColumnCount = gridColumnCount,
              onGridColumnCountChange = onGridColumnCountChange,
              onBookFolderClick = onBookFolderClick,
              onSettingsClick = onSettingsClick,
            )
          }
        },
      )
    },
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = horizontalPadding),
  )
}
