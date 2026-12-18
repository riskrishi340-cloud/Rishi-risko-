package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CinematicDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = RichBlack,
    primaryContainer = GoldDark,
    onPrimaryContainer = GoldLight,
    secondary = GoldMuted,
    onSecondary = RichBlack,
    secondaryContainer = CardSurfaceElevated,
    onSecondaryContainer = TextPrimary,
    background = RichBlack,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    error = AccentRed,
    onError = RichBlack,
    outline = GoldMuted
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to cinematic dark for RISHI RISKO
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
  val colorScheme = CinematicDarkColorScheme

  MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content
  )
}
