package io.github.falseavarice.listenn.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun GlassListItem(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  overlineContent: (@Composable () -> Unit)? = null,
  supportingContent: (@Composable () -> Unit)? = null,
  leadingContent: (@Composable () -> Unit)? = null,
  trailingContent: (@Composable () -> Unit)? = null,
  headlineContent: @Composable () -> Unit,
) {
  ListItem(
    content = headlineContent,
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 3.dp)
      .glassSurface(shape = MaterialTheme.shapes.medium)
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    overlineContent = overlineContent,
    supportingContent = supportingContent,
    leadingContent = leadingContent,
    trailingContent = trailingContent,
    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
  )
}
