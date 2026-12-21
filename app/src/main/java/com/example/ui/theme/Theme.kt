package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SakiLightColors = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = PureWhite,
  primaryContainer = EmeraldContainer,
  onPrimaryContainer = OnEmeraldContainer,
  secondary = AmberAccent,
  onSecondary = PureWhite,
  secondaryContainer = AmberContainer,
  onSecondaryContainer = OnAmberContainer,
  tertiary = SuccessGreen,
  onTertiary = PureWhite,
  background = WarmPaper,
  onBackground = InkCharcoal,
  surface = PureWhite,
  onSurface = InkCharcoal,
  surfaceVariant = SoftStone,
  onSurfaceVariant = MutedSlate,
  outline = HairlineBorder,
  outlineVariant = Color(0xFFE7EAE5),
  error = DangerRed,
  onError = PureWhite,
)

private val SakiDarkColors = darkColorScheme(
  primary = Color(0xFF53C29B),
  onPrimary = Color(0xFF003828),
  primaryContainer = Color(0xFF134836),
  onPrimaryContainer = Color(0xFFC5F2DF),
  secondary = Color(0xFFFFA76D),
  onSecondary = Color(0xFF4B1E02),
  secondaryContainer = Color(0xFF5C2B0C),
  onSecondaryContainer = Color(0xFFFFDEC9),
  tertiary = Color(0xFF6DD599),
  onTertiary = Color(0xFF00391D),
  background = DarkCanvas,
  onBackground = DarkInk,
  surface = DarkSurface,
  onSurface = DarkInk,
  surfaceVariant = DarkCard,
  onSurfaceVariant = DarkMuted,
  outline = DarkBorder,
  outlineVariant = Color(0xFF232C28),
  error = Color(0xFFFF7A6B),
  onError = Color(0xFF410002),
)

val SakiShapes = Shapes(
  small = RoundedCornerShape(8.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun SakiMartTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colors = if (darkTheme) SakiDarkColors else SakiLightColors
  MaterialTheme(
    colorScheme = colors,
    typography = SakiTypography,
    shapes = SakiShapes,
    content = content,
  )
}
