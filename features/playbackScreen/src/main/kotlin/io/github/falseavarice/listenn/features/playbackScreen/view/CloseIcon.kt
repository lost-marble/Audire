package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import io.github.falseavarice.listenn.core.strings.R
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons

@Composable
internal fun CloseIcon(
  onCloseClick: () -> Unit,
  tint: Color = MaterialTheme.colorScheme.onSurface,
) {
  PlaybackIconButton(
    imageVector = ListennIcons.ArrowBack,
    contentDescription = stringResource(id = R.string.common_action_close),
    tint = tint,
    onClick = onCloseClick,
  )
}
