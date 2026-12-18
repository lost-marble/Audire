package io.github.falseavarice.listenn.core.ui

import android.content.Context
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import coil.disk.DiskCache
import coil.imageLoader
import coil.request.ImageRequest
import coil.size.Precision
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException

data class CoverPalette(
  val highlight: Color,
  val accent: Color,
  val shade: Color,
)

@Composable
fun rememberCoverPalette(cover: String?): CoverPalette? {
  val context = LocalContext.current.applicationContext
  val palette by produceState(cover?.let(CoverPalettes::cached), cover, context) {
    value = cover?.let { CoverPalettes.load(context, it) }
  }
  return palette
}

@OptIn(ExperimentalCoilApi::class)
private object CoverPalettes {
  private val memory = LruCache<String, CoverPalette>(256)
  private val locks = List(16) { Mutex() }
  private val dispatcher = Dispatchers.IO.limitedParallelism(2)
  private var disk: DiskCache? = null

  fun cached(cover: String): CoverPalette? = memory.get(cover)

  suspend fun load(
    context: Context,
    cover: String,
  ): CoverPalette? {
    cached(cover)?.let { return it }
    return withContext(dispatcher) {
      // Replacing a book cover gives it a new file URI, which also invalidates the cached palette.
      val lock = locks[(cover.hashCode() and Int.MAX_VALUE) % locks.size]
      lock.withLock {
        cached(cover)?.let { return@withLock it }
        val cache = diskCache(context)
        val palette = read(cache, cover) ?: extract(context, cover)?.also { write(cache, cover, it) }
        palette?.also { memory.put(cover, it) }
      }
    }
  }

  @Synchronized
  private fun diskCache(context: Context): DiskCache = disk ?: DiskCache.Builder()
    .directory(File(context.cacheDir, "cover-palettes-v1"))
    .maxSizeBytes(48 * 1024L)
    .build()
    .also { disk = it }

  private fun read(
    cache: DiskCache,
    cover: String,
  ): CoverPalette? = try {
    cache.openSnapshot(cover)?.use { snapshot ->
      DataInputStream(snapshot.data.toFile().inputStream().buffered()).use { input ->
        CoverPalette(Color(input.readInt()), Color(input.readInt()), Color(input.readInt()))
      }
    }
  } catch (_: IOException) {
    null
  }

  private fun write(
    cache: DiskCache,
    cover: String,
    palette: CoverPalette,
  ) {
    val editor = try {
      cache.openEditor(cover)
    } catch (_: IOException) {
      null
    } ?: return
    try {
      editor.metadata.toFile().writeBytes(byteArrayOf())
      DataOutputStream(editor.data.toFile().outputStream().buffered()).use { output ->
        output.writeInt(palette.highlight.toArgb())
        output.writeInt(palette.accent.toArgb())
        output.writeInt(palette.shade.toArgb())
      }
      editor.commit()
    } catch (_: IOException) {
      try {
        editor.abort()
      } catch (_: IOException) {
        // A failed cache write should still leave the palette available in memory.
      }
    }
  }

  private suspend fun extract(
    context: Context,
    cover: String,
  ): CoverPalette? {
    val request = ImageRequest.Builder(context)
      .data(cover)
      .size(80, 80)
      .precision(Precision.EXACT)
      .allowHardware(false)
      .build()
    val bitmap = context.imageLoader.execute(request).drawable?.toBitmap() ?: return null
    val palette = Palette.from(bitmap).clearFilters().maximumColorCount(12).generate()
    val dominant = palette.dominantSwatch ?: return null
    val highlight = palette.vibrantSwatch ?: dominant
    val accent = listOfNotNull(palette.lightVibrantSwatch, palette.mutedSwatch, dominant)
      .firstOrNull { it.rgb != highlight.rgb }
      ?: highlight
    val shade = palette.darkVibrantSwatch ?: palette.darkMutedSwatch ?: dominant
    return CoverPalette(Color(highlight.rgb), Color(accent.rgb), Color(shade.rgb))
  }
}
