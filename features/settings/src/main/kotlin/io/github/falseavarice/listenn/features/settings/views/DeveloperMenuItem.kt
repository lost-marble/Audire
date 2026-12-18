package io.github.falseavarice.listenn.features.settings.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.falseavarice.listenn.core.strings.R as StringsR
import androidx.compose.ui.Modifier
import io.github.falseavarice.listenn.core.ui.GlassListItem
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons

@Composable
internal fun DeveloperMenuItem(onClick: () -> Unit) {
  GlassListItem(
    onClick = {
      onClick()
    },
    leadingContent = {
      Icon(
        imageVector = ListennIcons.Laptop,
        contentDescription = null,
      )
    },
  ) {
    Text(
      text = stringResource(StringsR.string.developer_menu),
    )
  }
}
