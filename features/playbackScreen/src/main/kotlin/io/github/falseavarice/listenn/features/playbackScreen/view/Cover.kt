package io.github.falseavarice.listenn.features.playbackScreen.view

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.ui.sharedCoverElementModifier
import io.github.falseavarice.listenn.core.strings.R as StringsR
import io.github.falseavarice.listenn.core.ui.R as UiR

@Composable
internal fun Cover(
  bookId: BookId,
  onDoubleClick: () -> Unit,
  cover: String?,
  onCoverLoad: ((Float) -> Unit)? = null,
) {
  AsyncImage(
    modifier = Modifier
      .fillMaxSize()
      .sharedCoverElementModifier(bookId)
      .shadow(14.dp, MaterialTheme.shapes.large)
      .clip(MaterialTheme.shapes.large)
      .pointerInput(Unit) {
        detectTapGestures(
          onDoubleTap = {
            onDoubleClick()
          },
        )
      },
    contentScale = ContentScale.Crop,
    model = cover,
    onSuccess = { state ->
      val drawable = state.result.drawable
      if (drawable.intrinsicWidth > 0 && drawable.intrinsicHeight > 0) {
        onCoverLoad?.invoke(drawable.intrinsicWidth.toFloat() / drawable.intrinsicHeight.toFloat())
      }
    },
    placeholder = null,
    fallback = painterResource(id = UiR.drawable.album_art),
    error = painterResource(id = UiR.drawable.album_art),
    contentDescription = stringResource(id = StringsR.string.cover_title),
  )
}
