package io.github.falseavarice.listenn.features.settings.developer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.falseavarice.listenn.core.strings.R as StringsR
import androidx.compose.ui.Modifier
import io.github.falseavarice.listenn.core.ui.GlassListItem

@Composable
internal fun BooleanFeatureFlagRow(
  viewState: DeveloperSettingsViewState.FeatureFlagViewState.BooleanFlag,
  clearOverride: () -> Unit,
  setOverride: (Boolean) -> Unit,
) {
  GlassListItem(
    onClick = {
      setOverride(!viewState.value)
    },
    supportingContent = {
      Column {
        Text(viewState.description)
        Text(if (viewState.isOverridden) stringResource(StringsR.string.developer_override_active) else stringResource(StringsR.string.developer_remote_config))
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
        Switch(
          checked = viewState.value,
          onCheckedChange = {
            setOverride(it)
          },
        )
      }
    },
  ) {
    Text(viewState.key)
  }
}
