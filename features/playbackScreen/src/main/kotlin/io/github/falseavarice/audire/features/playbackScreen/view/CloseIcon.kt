package io.github.falseavarice.audire.features.playbackScreen.view

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import io.github.falseavarice.audire.core.strings.R
import io.github.falseavarice.audire.core.ui.icons.AudireIcons

@Composable
internal fun CloseIcon(
  onCloseClick: () -> Unit,
  tint: Color = MaterialTheme.colorScheme.onSurface,
) {
  PlaybackIconButton(
    imageVector = AudireIcons.ArrowBack,
    contentDescription = stringResource(id = R.string.common_action_close),
    tint = tint,
    onClick = onCloseClick,
  )
}
