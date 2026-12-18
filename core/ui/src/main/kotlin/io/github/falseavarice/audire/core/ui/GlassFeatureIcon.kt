package io.github.falseavarice.audire.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

private val featureGlass = Brush.linearGradient(
  0f to Color(0xBFF1FFFB),
  0.22f to Color(0xD12B6563),
  0.52f to Color(0xEB063633),
  0.8f to Color(0xD5166254),
  1f to Color(0xBF88FFD3),
)

@Composable
fun GlassFeatureIcon(
  imageVector: ImageVector,
  modifier: Modifier = Modifier,
) {
  Box(modifier, contentAlignment = Alignment.Center) {
    Box(
      modifier = Modifier
        .sizeIn(maxWidth = 112.dp, maxHeight = 112.dp)
        .aspectRatio(1f)
        .glassSurface(
          shape = RoundedCornerShape(28),
          gradient = featureGlass,
          lightForeground = true,
          elevation = 6.dp,
        ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = imageVector,
        contentDescription = null,
        modifier = Modifier.fillMaxSize(0.5f),
        tint = Color(0xFFE1FFF3),
      )
    }
  }
}
