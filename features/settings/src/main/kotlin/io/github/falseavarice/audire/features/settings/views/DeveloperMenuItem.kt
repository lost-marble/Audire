package io.github.falseavarice.audire.features.settings.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.falseavarice.audire.core.strings.R as StringsR
import androidx.compose.ui.Modifier
import io.github.falseavarice.audire.core.ui.GlassListItem
import io.github.falseavarice.audire.core.ui.icons.AudireIcons

@Composable
internal fun DeveloperMenuItem(onClick: () -> Unit) {
  GlassListItem(
    onClick = {
      onClick()
    },
    leadingContent = {
      Icon(
        imageVector = AudireIcons.Laptop,
        contentDescription = null,
      )
    },
  ) {
    Text(
      text = stringResource(StringsR.string.developer_menu),
    )
  }
}
