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

private val LightColorScheme =
  lightColorScheme(
    primary = BrandOrange,
    onPrimary = Color.White,
    primaryContainer = WarmPeachSurface,
    onPrimaryContainer = BrandOrangeDark,
    secondary = BrandEmber,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE5D6),
    onSecondaryContainer = InkDark,
    tertiary = StatusTransitBlue,
    onTertiary = Color.White,
    background = CanvasBg,
    onBackground = InkDark,
    surface = Color.White,
    onSurface = InkDark,
    surfaceVariant = WarmWhite,
    onSurfaceVariant = InkMuted,
    outline = WarmBorder,
    outlineVariant = Color(0xFFEAE0D7),
    error = StatusRed,
    onError = Color.White,
    errorContainer = StatusRedBg,
    onErrorContainer = StatusRedDark,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = BrandWarm,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF4A2511),
    onPrimaryContainer = Color(0xFFFFD8C2),
    secondary = BrandEmber,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3E2219),
    onSecondaryContainer = Color(0xFFFFDBD0),
    tertiary = Color(0xFF6B9EFF),
    onTertiary = Color(0xFF0A1E4D),
    background = DarkBg,
    onBackground = Color(0xFFF6EFEA),
    surface = DarkSurface,
    onSurface = Color(0xFFF6EFEA),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFBFAEA3),
    outline = DarkBorder,
    outlineVariant = Color(0xFF332822),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF5C1414),
    onErrorContainer = Color(0xFFFEE2E2),
  )

val TedoolsShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun TedoolsTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = TedoolsTypography,
    shapes = TedoolsShapes,
    content = content,
  )
}
