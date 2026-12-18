package io.github.falseavarice.audire.features.settings.views

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.falseavarice.audire.core.ui.GlassListItem
import io.github.falseavarice.audire.core.ui.icons.AudireIcons
import io.github.falseavarice.audire.core.strings.R as StringsR

@Composable
internal fun AppVersion(
  appVersion: String,
  onClick: () -> Unit,
  onDiscordClick: () -> Unit,
) {
  GlassListItem(
    onClick = onClick,
    leadingContent = {
      Icon(
        imageVector = AudireIcons.Tag,
        contentDescription = stringResource(StringsR.string.settings_about_app_version_title),
      )
    },
    supportingContent = {
      Text(
        text = appVersion,
        color = LocalContentColor.current.copy(alpha = 0.5F),
      )
    },
    trailingContent = {
      IconButton(onClick = onDiscordClick) {
        Icon(
          imageVector = AudireIcons.Discord,
          contentDescription = stringResource(StringsR.string.settings_support_discord),
          modifier = Modifier.size(20.dp),
          tint = LocalContentColor.current.copy(alpha = 0.65F),
        )
      }
    },
  ) {
    Text(
      text = stringResource(StringsR.string.settings_about_app_version_title),
      color = LocalContentColor.current.copy(alpha = 0.5F),
    )
  }
}
