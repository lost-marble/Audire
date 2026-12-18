package io.github.falseavarice.listenn.features.folderPicker.addcontent

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.falseavarice.listenn.core.strings.R
import io.github.falseavarice.listenn.core.ui.GlassTopBar
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons

@Composable
internal fun SelectFolderAppBar(onBack: () -> Unit) {
  GlassTopBar(
    title = { },
    navigationIcon = {
      IconButton(onClick = onBack) {
        Icon(
          imageVector = ListennIcons.ArrowBack,
          contentDescription = stringResource(id = R.string.common_action_close),
        )
      }
    },
  )
}
