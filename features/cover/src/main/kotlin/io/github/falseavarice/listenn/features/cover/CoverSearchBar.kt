package io.github.falseavarice.listenn.features.cover

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.strings.R
import io.github.falseavarice.listenn.core.ui.GlassSearchBar
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons

@Suppress("DEPRECATION")
@Composable
internal fun CoverSearchBar(
  onCloseClick: () -> Unit,
  onQueryChange: (String) -> Unit,
  viewState: SelectCoverFromInternetViewModel.ViewState,
) {
  GlassSearchBar(
    inputField = {
      SearchBarDefaults.InputField(
        query = viewState.query,
        onQueryChange = onQueryChange,
        onSearch = {},
        expanded = false,
        onExpandedChange = {},
        enabled = true,
        placeholder = null,
        leadingIcon = {
          IconButton(onClick = onCloseClick) {
            Icon(
              imageVector = ListennIcons.ArrowBack,
              contentDescription = stringResource(id = R.string.common_action_close),
            )
          }
        },
        trailingIcon = {
          IconButton(
            onClick = {
              onQueryChange("")
            },
          ) {
            Icon(
              imageVector = ListennIcons.Close,
              contentDescription = stringResource(id = R.string.common_action_delete),
            )
          }
        },
        interactionSource = null,
      )
    },
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp),
  )
}
