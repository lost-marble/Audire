package io.github.falseavarice.listenn.features.settings.developer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.falseavarice.listenn.core.strings.R as StringsR
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.falseavarice.listenn.core.ui.GlassListItem

@Composable
internal fun StringFeatureFlagRow(
  viewState: DeveloperSettingsViewState.FeatureFlagViewState.StringFlag,
  clearOverride: () -> Unit,
  setOverride: (String) -> Unit,
) {
  var showDialog by remember { mutableStateOf(false) }
  GlassListItem(
    onClick = {
      showDialog = true
    },
    supportingContent = {
      Column {
        Text(viewState.description)
        Text(viewState.value)
      }
    },
    trailingContent = {
      Row {
        if (viewState.isOverridden) {
          TextButton(
            onClick = {
              clearOverride()
            },
          ) {
            Text(stringResource(StringsR.string.developer_reset))
          }
        }
        TextButton(
          onClick = {
            showDialog = true
          },
        ) {
          Text(stringResource(StringsR.string.common_action_edit))
        }
      }
    },
  ) {
    Text(viewState.key)
  }
  if (showDialog) {
    EditStringFeatureFlagDialog(
      key = viewState.key,
      initialValue = viewState.value,
      onDismiss = {
        showDialog = false
      },
      onConfirm = { value ->
        setOverride(value)
        showDialog = false
      },
    )
  }
}
