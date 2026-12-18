package io.github.falseavarice.listenn.features.cover.crop

import android.graphics.Bitmap
import android.graphics.Rect
import coil.size.Size
import coil.transform.Transformation

class CropTransformation(
  private val rect: Rect,
  private val sourceWidth: Int,
  private val sourceHeight: Int,
) : Transformation {

  override val cacheKey: String = "crop:$sourceWidth:$sourceHeight:${rect.flattenToString()}"

  override suspend fun transform(
    input: Bitmap,
    size: Size,
  ): Bitmap {
    val scaleFactorX = input.width.toFloat() / sourceWidth
    val scaleFactorY = input.height.toFloat() / sourceHeight

    val scaled = Rect(
      (rect.left * scaleFactorX).toInt(),
      (rect.top * scaleFactorY).toInt(),
      (rect.right * scaleFactorX).toInt(),
      (rect.bottom * scaleFactorY).toInt(),
    )

    require(scaled.intersect(0, 0, input.width, input.height) && !scaled.isEmpty)
    return Bitmap.createBitmap(
      input,
      scaled.left,
      scaled.top,
      scaled.width(),
      scaled.height(),
    )
  }
}
