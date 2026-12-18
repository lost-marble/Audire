package io.github.falseavarice.listenn.features.settings.developer

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.falseavarice.listenn.core.strings.R as StringsR
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.falseavarice.listenn.core.ui.GlassAlertDialog

@Composable
internal fun EditStringFeatureFlagDialog(
  key: String,
  initialValue: String,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  var value by remember(initialValue) { mutableStateOf(initialValue) }
  GlassAlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(key)
    },
    text = {
      OutlinedTextField(
        value = value,
        onValueChange = {
          value = it
        },
        singleLine = true,
      )
    },
    confirmButton = {
      TextButton(
        onClick = {
          onConfirm(value)
        },
      ) {
        Text(stringResource(StringsR.string.developer_save))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(StringsR.string.common_dialog_cancel))
      }
    },
  )
}
