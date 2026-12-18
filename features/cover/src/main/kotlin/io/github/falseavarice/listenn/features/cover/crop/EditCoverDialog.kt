package io.github.falseavarice.listenn.features.cover.crop

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.drawable.toBitmap
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.DialogSceneStrategy
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import io.github.falseavarice.listenn.core.common.rootGraphAs
import io.github.falseavarice.listenn.core.data.BookId
import io.github.falseavarice.listenn.core.logging.api.Logger
import io.github.falseavarice.listenn.core.scanner.CoverSaver
import io.github.falseavarice.listenn.core.ui.GlassAlertDialog
import io.github.falseavarice.listenn.navigation.Destination
import io.github.falseavarice.listenn.navigation.NavEntryProvider
import io.github.falseavarice.listenn.navigation.Navigator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import io.github.falseavarice.listenn.core.strings.R as StringsR

@ContributesTo(AppScope::class)
interface EditCoverComponent {
  val coverSaver: CoverSaver
}

@ContributesTo(AppScope::class)
interface EditCoverDialogProvider {

  @Provides
  @IntoSet
  fun editCoverDialogNavEntryProvider(navigator: Navigator): NavEntryProvider<*> = NavEntryProvider<Destination.EditCover> { key ->
    NavEntry(key, metadata = DialogSceneStrategy.dialog()) {
      EditCoverDialog(coverUri = key.cover, bookId = key.bookId, onDismiss = navigator::goBack)
    }
  }
}

@Composable
fun EditCoverDialog(
  coverUri: Uri,
  bookId: BookId,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var cropOverlay: CropOverlay? by remember { mutableStateOf(null) }
  var imageWidth by remember { mutableIntStateOf(0) }
  var imageHeight by remember { mutableIntStateOf(0) }

  var saving by remember { mutableStateOf(false) }
  var saveFailed by remember { mutableStateOf(false) }
  var loadFailed by remember(coverUri) { mutableStateOf(false) }
  var loaded by remember(coverUri) { mutableStateOf(false) }
  var attempt by remember { mutableIntStateOf(0) }

  GlassAlertDialog(
    modifier = modifier,
    onDismissRequest = { if (!saving) onDismiss() },
    title = { Text(text = stringResource(StringsR.string.cover_title)) },
    text = {
      Column {
        Box {
          key(coverUri, attempt) {
            AsyncImage(
              model = coverUri,
              contentDescription = stringResource(StringsR.string.cover_content_description_selectable),
              onSuccess = {
                loaded = true
                loadFailed = false
              },
              onError = {
                loaded = false
                loadFailed = true
              },
              modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged {
                  imageWidth = it.width
                  imageHeight = it.height
                },
            )
          }

          if (loaded && imageWidth > 0 && imageHeight > 0) {
            AndroidView(
              modifier = Modifier
                .width(with(LocalDensity.current) { imageWidth.toDp() })
                .height(with(LocalDensity.current) { imageHeight.toDp() }),
              factory = { ctx ->
                CropOverlay(ctx).apply {
                  selectionOn = true
                  cropOverlay = this
                }
              },
            )
          }
        }
        if (loadFailed || saveFailed) {
          Text(text = stringResource(StringsR.string.common_error_generic_message))
        }
      }
    },
    confirmButton = {
      TextButton(
        enabled = !saving && (loadFailed || (loaded && cropOverlay != null && imageWidth > 0 && imageHeight > 0)),
        onClick = {
          if (saving) return@TextButton
          if (loadFailed) {
            loadFailed = false
            attempt++
            return@TextButton
          }
          val rect = cropOverlay?.selectedRect
          if (rect == null || rect.isEmpty) {
            saveFailed = true
            return@TextButton
          }
          val crop = CropTransformation(rect, imageWidth, imageHeight)
          saving = true
          saveFailed = false
          scope.launch {
            val saved = try {
              val request = ImageRequest.Builder(context)
                .data(coverUri)
                .allowHardware(false)
                .transformations(crop)
                .build()
              val result = context.imageLoader.execute(request)
              result is SuccessResult && rootGraphAs<EditCoverComponent>().coverSaver.save(bookId, result.drawable.toBitmap())
            } catch (e: CancellationException) {
              throw e
            } catch (e: Exception) {
              Logger.w(e, "Could not prepare replacement cover")
              false
            } finally {
              saving = false
            }
            if (saved) onDismiss() else saveFailed = true
          }
        },
      ) {
        val label = if (loadFailed || saveFailed) {
          StringsR.string.common_error_generic_retry
        } else {
          StringsR.string.common_dialog_confirm
        }
        Text(text = stringResource(label))
      }
    },
    dismissButton = {
      TextButton(enabled = !saving, onClick = onDismiss) {
        Text(text = stringResource(StringsR.string.common_dialog_cancel))
      }
    },
  )
}
