package io.github.falseavarice.listenn.features.bookOverview.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.falseavarice.listenn.core.ui.GlassDropdownMenu
import io.github.falseavarice.listenn.core.ui.icons.ListennIcons
import io.github.falseavarice.listenn.core.strings.R as StringsR

@Composable
internal fun GridColumnsIcon(
  gridColumnCount: Int,
  onGridColumnCountChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }

  Box(modifier) {
    IconButton(onClick = { expanded = true }) {
      Icon(
        imageVector = ListennIcons.GridView,
        contentDescription = stringResource(StringsR.string.grid_columns_title),
      )
    }

    GlassDropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
    ) {
      listOf(
        1 to StringsR.string.grid_columns_one,
        2 to StringsR.string.grid_columns_two,
        3 to StringsR.string.grid_columns_three,
      ).forEach { (count, stringRes) ->
        DropdownMenuItem(
          text = { Text(stringResource(stringRes)) },
          trailingIcon = if (count == gridColumnCount) {
            {
              Icon(
                imageVector = ListennIcons.Check,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
            }
          } else {
            null
          },
          onClick = {
            expanded = false
            onGridColumnCountChange(count)
          },
        )
      }
    }
  }
}
