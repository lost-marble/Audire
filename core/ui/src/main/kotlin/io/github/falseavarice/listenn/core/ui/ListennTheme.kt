package io.github.falseavarice.listenn.core.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import io.github.falseavarice.listenn.core.data.ThemeColor
import io.github.falseavarice.listenn.core.data.ThemeMode

private val ListennBlue = Color(0xFF2365AB)

private val GlassShapes = Shapes(
  extraSmall = RoundedCornerShape(10.dp),
  small = RoundedCornerShape(16.dp),
  medium = RoundedCornerShape(22.dp),
  large = RoundedCornerShape(28.dp),
  extraLarge = RoundedCornerShape(34.dp),
)

private val GlassTypography = Typography().let {
  it.copy(
    displayMedium = it.displayMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-1.6).sp),
    headlineLarge = it.headlineLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-1).sp),
    headlineMedium = it.headlineMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.65).sp),
    headlineSmall = it.headlineSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.45).sp),
    titleLarge = it.titleLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.4).sp),
    titleMedium = it.titleMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
    labelMedium = it.labelMedium.copy(letterSpacing = 0.1.sp, fontFeatureSettings = "tnum"),
    labelSmall = it.labelSmall.copy(letterSpacing = 0.1.sp, fontFeatureSettings = "tnum"),
  )
}

@Composable
fun usesDarkGlass(
  themeMode: ThemeMode,
  themeColor: ThemeColor,
): Boolean = when (themeMode) {
  ThemeMode.Light -> false
  ThemeMode.FollowSystem, ThemeMode.Dynamic -> isSystemInDarkTheme()
  ThemeMode.Custom -> remember(themeColor) {
    val baseColor = Color(themeColor.parseColor())
    (0.299f * baseColor.red + 0.587f * baseColor.green + 0.114f * baseColor.blue) < 0.45f
  }
  else -> true
}

@Composable
fun ListennTheme(
  modifier: Modifier = Modifier,
  themeMode: ThemeMode = ThemeMode.DynamicDark,
  themeColor: ThemeColor = ThemeColor(),
  backdropPalette: CoverPalette? = null,
  content: @Composable () -> Unit,
) {
  val darkTheme = usesDarkGlass(themeMode, themeColor)
  val colorScheme = when (themeMode) {
    ThemeMode.Dynamic, ThemeMode.DynamicDark -> {
      val scheme = if (Build.VERSION.SDK_INT >= 31) {
        systemDynamicColorScheme(darkTheme)
      } else {
        rememberDynamicColorScheme(primary = ListennBlue, isDark = darkTheme)
      }
      scheme.withGlassNeutrals(darkTheme)
    }
    ThemeMode.Amoled -> {
      rememberDynamicColorScheme(
        primary = Color(0xFFE5E5E5),
        secondary = Color(0xFFCCCCCC),
        neutral = Color.Black,
        neutralVariant = Color(0xFF1C1C1E),
        isDark = true,
        style = PaletteStyle.TonalSpot,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
        modifyColorScheme = {
          it.copy(
            primary = Color(0xFFE5E5E5),
            onPrimary = Color.Black,
            primaryContainer = Color(0xFF2C2C2E),
            onPrimaryContainer = Color.White,
            secondary = Color(0xFFCCCCCC),
            onSecondary = Color.Black,
            background = Color.Black,
            surface = Color.Black,
            surfaceDim = Color.Black,
            surfaceBright = Color(0xFF1C1C1E),
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0A0A0A),
            surfaceContainer = Color(0xFF121212),
            surfaceContainerHigh = Color(0xFF1C1C1E),
            surfaceContainerHighest = Color(0xFF242426),
            onBackground = Color(0xFFF1F1F1),
            onSurface = Color(0xFFF1F1F1),
            onSurfaceVariant = Color(0xFFB0B0B0),
          )
        },
      )
    }
    ThemeMode.CatppuccinMocha -> {
      rememberDynamicColorScheme(
        primary = Color(0xFFCBA6F7),
        secondary = Color(0xFF89B4FA),
        neutral = Color(0xFF1E1E2E),
        neutralVariant = Color(0xFF313244),
        isDark = true,
        style = PaletteStyle.Expressive,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
        modifyColorScheme = {
          it.copy(
            primary = Color(0xFFCBA6F7),
            onPrimary = Color(0xFF11111B),
            secondary = Color(0xFF89B4FA),
            onSecondary = Color(0xFF11111B),
            background = Color(0xFF11111B),
            surface = Color(0xFF181825),
            surfaceDim = Color(0xFF11111B),
            surfaceBright = Color(0xFF313244),
            surfaceContainerLowest = Color(0xFF11111B),
            surfaceContainerLow = Color(0xFF181825),
            surfaceContainer = Color(0xFF1E1E2E),
            surfaceContainerHigh = Color(0xFF313244),
            surfaceContainerHighest = Color(0xFF45475A),
            onBackground = Color(0xFFCDD6F4),
            onSurface = Color(0xFFCDD6F4),
            onSurfaceVariant = Color(0xFFA6ADC8),
          )
        },
      )
    }
    ThemeMode.DarkGray, ThemeMode.ClassicYouTube -> {
      rememberDynamicColorScheme(
        primary = Color(0xFFE2E2E2),
        secondary = Color(0xFFB0B0B0),
        neutral = Color(0xFF0F0F0F),
        neutralVariant = Color(0xFF282828),
        isDark = true,
        style = PaletteStyle.TonalSpot,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
        modifyColorScheme = {
          it.copy(
            primary = Color(0xFFE2E2E2),
            onPrimary = Color(0xFF1A1A1A),
            primaryContainer = Color(0xFF383838),
            onPrimaryContainer = Color(0xFFF1F1F1),
            secondary = Color(0xFFB0B0B0),
            onSecondary = Color(0xFF1E1E1E),
            background = Color(0xFF212121),
            surface = Color(0xFF212121),
            surfaceDim = Color(0xFF191919),
            surfaceBright = Color(0xFF383838),
            surfaceContainerLowest = Color(0xFF191919),
            surfaceContainerLow = Color(0xFF1C1C1C),
            surfaceContainer = Color(0xFF262626),
            surfaceContainerHigh = Color(0xFF303030),
            surfaceContainerHighest = Color(0xFF3B3B3B),
            onBackground = Color(0xFFF1F1F1),
            onSurface = Color(0xFFF1F1F1),
            onSurfaceVariant = Color(0xFFB0B0B0),
          )
        },
      )
    }
    ThemeMode.DarkPink -> {
      rememberPresetColorScheme(
        primary = Color(0xFFF48FB1),
        onPrimary = Color(0xFF4A0027),
        bgColor = Color(0xFF381537),
        surfaceColor = Color(0xFF381537),
        containerColor = Color(0xFF4A1E49),
        containerHighColor = Color(0xFF5A2559),
        onBgColor = Color(0xFFFDF0F5),
        onSurfaceVarColor = Color(0xFFE2BFD2),
      )
    }
    ThemeMode.DarkBlue -> {
      rememberPresetColorScheme(
        primary = Color(0xFF82B1FF),
        onPrimary = Color(0xFF002766),
        bgColor = Color(0xFF0A224A),
        surfaceColor = Color(0xFF0A224A),
        containerColor = Color(0xFF113061),
        containerHighColor = Color(0xFF193E7A),
        onBgColor = Color(0xFFF0F4FF),
        onSurfaceVarColor = Color(0xFFB4C8E8),
      )
    }
    ThemeMode.DarkGreen -> {
      rememberPresetColorScheme(
        primary = Color(0xFF81C784),
        onPrimary = Color(0xFF00390F),
        bgColor = Color(0xFF0B3B14),
        surfaceColor = Color(0xFF0B3B14),
        containerColor = Color(0xFF134E1D),
        containerHighColor = Color(0xFF1B6127),
        onBgColor = Color(0xFFF0F9F1),
        onSurfaceVarColor = Color(0xFFB5D8B8),
      )
    }
    ThemeMode.DarkYellow -> {
      rememberPresetColorScheme(
        primary = Color(0xFFFFD54F),
        onPrimary = Color(0xFF3B2F00),
        bgColor = Color(0xFF453C05),
        surfaceColor = Color(0xFF453C05),
        containerColor = Color(0xFF574C0A),
        containerHighColor = Color(0xFF6B5E10),
        onBgColor = Color(0xFFFFFDF0),
        onSurfaceVarColor = Color(0xFFDDD5A8),
      )
    }
    ThemeMode.DarkOrange -> {
      rememberPresetColorScheme(
        primary = Color(0xFFFFAB40),
        onPrimary = Color(0xFF421900),
        bgColor = Color(0xFF4A2305),
        surfaceColor = Color(0xFF4A2305),
        containerColor = Color(0xFF5E2E0A),
        containerHighColor = Color(0xFF73390F),
        onBgColor = Color(0xFFFFF6F0),
        onSurfaceVarColor = Color(0xFFE5C4AC),
      )
    }
    ThemeMode.DarkRed -> {
      rememberPresetColorScheme(
        primary = Color(0xFFFF5252),
        onPrimary = Color(0xFF4A0000),
        bgColor = Color(0xFF4D0707),
        surfaceColor = Color(0xFF4D0707),
        containerColor = Color(0xFF610E0E),
        containerHighColor = Color(0xFF751515),
        onBgColor = Color(0xFFFFF0F0),
        onSurfaceVarColor = Color(0xFFE2B7B7),
      )
    }
    ThemeMode.Custom -> {
      val baseColor = Color(themeColor.parseColor())

      val hsv = FloatArray(3)
      android.graphics.Color.colorToHSV(baseColor.toArgb(), hsv)
      val effectiveHue = if (hsv[1] >= 0.12f) hsv[0] else themeColor.hue.toFloat()

      val primary = if (darkTheme) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(effectiveHue, 0.65f, 0.95f)))
      } else {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(effectiveHue, 0.80f, 0.45f)))
      }

      val containerLow: Color
      val container: Color
      val containerHigh: Color
      val containerHighest: Color

      if (darkTheme) {
        containerLow = Color.White.copy(alpha = 0.06f).compositeOver(baseColor)
        container = Color.White.copy(alpha = 0.10f).compositeOver(baseColor)
        containerHigh = Color.White.copy(alpha = 0.14f).compositeOver(baseColor)
        containerHighest = Color.White.copy(alpha = 0.18f).compositeOver(baseColor)
      } else {
        containerLow = Color.White.copy(alpha = 0.40f).compositeOver(baseColor)
        container = Color.White.copy(alpha = 0.65f).compositeOver(baseColor)
        containerHigh = Color.Black.copy(alpha = 0.06f).compositeOver(baseColor)
        containerHighest = Color.Black.copy(alpha = 0.10f).compositeOver(baseColor)
      }

      val onBg = if (darkTheme) Color(0xFFF1F1F1) else Color(0xFF1C1B1F)
      val onSurface = if (darkTheme) Color(0xFFF1F1F1) else Color(0xFF1C1B1F)
      val onSurfaceVar = if (darkTheme) Color(0xFFB0B0B0) else Color(0xFF49454F)
      val onPri = if (darkTheme) Color(0xFF1A1A1A) else Color.White

      rememberDynamicColorScheme(
        primary = primary,
        neutral = baseColor,
        neutralVariant = container,
        isDark = darkTheme,
        style = PaletteStyle.TonalSpot,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
        modifyColorScheme = {
          it.copy(
            primary = primary,
            onPrimary = onPri,
            primaryContainer = container,
            onPrimaryContainer = onBg,
            background = baseColor,
            surface = baseColor,
            surfaceDim = baseColor,
            surfaceBright = containerHigh,
            surfaceContainerLowest = baseColor,
            surfaceContainerLow = containerLow,
            surfaceContainer = container,
            surfaceContainerHigh = containerHigh,
            surfaceContainerHighest = containerHighest,
            onBackground = onBg,
            onSurface = onSurface,
            onSurfaceVariant = onSurfaceVar,
          )
        },
      )
    }
    ThemeMode.FollowSystem, ThemeMode.Light, ThemeMode.Dark -> {
      rememberDynamicColorScheme(
        primary = ListennBlue,
        secondary = Color(0xFF605B9E),
        isDark = darkTheme,
        style = PaletteStyle.TonalSpot,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
      ).withGlassNeutrals(darkTheme)
    }
  }
  MaterialTheme(
    colorScheme = colorScheme,
    shapes = GlassShapes,
    typography = GlassTypography,
  ) {
    Surface(
      modifier = modifier.fillMaxSize().glassBackdrop(backdropPalette),
      color = Color.Transparent,
      contentColor = colorScheme.onSurface,
      content = content,
    )
  }
}

private fun ColorScheme.withGlassNeutrals(dark: Boolean): ColorScheme = if (dark) {
  copy(
    background = Color(0xFF0D1423),
    surface = Color(0xFF101827),
    surfaceDim = Color(0xFF0D1423),
    surfaceBright = Color(0xFF303D55),
    surfaceContainerLowest = Color(0xFF0B1220),
    surfaceContainerLow = Color(0xFF141F32),
    surfaceContainer = Color(0xFF1B2940),
    surfaceContainerHigh = Color(0xFF24344E),
    surfaceContainerHighest = Color(0xFF30425E),
    onBackground = Color(0xFFF1F5FD),
    onSurface = Color(0xFFF1F5FD),
    onSurfaceVariant = Color(0xFFC0CDDF),
    outlineVariant = Color(0xFF3F4E66),
  )
} else {
  copy(
    background = Color(0xFFE6EEF9),
    surface = Color(0xFFF2F6FD),
    surfaceDim = Color(0xFFD9E5F5),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF5FD),
    surfaceContainer = Color(0xFFE7EFFB),
    surfaceContainerHigh = Color(0xFFDCE8F8),
    surfaceContainerHighest = Color(0xFFD1DFF2),
    onBackground = Color(0xFF142134),
    onSurface = Color(0xFF142134),
    onSurfaceVariant = Color(0xFF485972),
    outlineVariant = Color(0xFFBAC9DE),
  )
}

@Composable
private fun rememberPresetColorScheme(
  primary: Color,
  onPrimary: Color,
  bgColor: Color,
  surfaceColor: Color,
  containerColor: Color,
  containerHighColor: Color,
  onSurfaceVarColor: Color,
  onBgColor: Color = Color(0xFFF8F8F8),
): ColorScheme = rememberDynamicColorScheme(
  primary = primary,
  neutral = bgColor,
  neutralVariant = containerColor,
  isDark = true,
  style = PaletteStyle.TonalSpot,
  specVersion = ColorSpec.SpecVersion.SPEC_2025,
  modifyColorScheme = {
    it.copy(
      primary = primary,
      onPrimary = onPrimary,
      primaryContainer = containerColor,
      onPrimaryContainer = onBgColor,
      background = bgColor,
      surface = surfaceColor,
      surfaceDim = bgColor,
      surfaceBright = containerHighColor,
      surfaceContainerLowest = bgColor,
      surfaceContainerLow = surfaceColor,
      surfaceContainer = containerColor,
      surfaceContainerHigh = containerHighColor,
      surfaceContainerHighest = containerHighColor,
      onBackground = onBgColor,
      onSurface = onBgColor,
      onSurfaceVariant = onSurfaceVarColor,
    )
  },
)

@RequiresApi(31)
@Composable
private fun systemDynamicColorScheme(darkTheme: Boolean): ColorScheme {
  return if (darkTheme) {
    dynamicDarkColorScheme(LocalContext.current)
  } else {
    dynamicLightColorScheme(LocalContext.current)
  }
}
