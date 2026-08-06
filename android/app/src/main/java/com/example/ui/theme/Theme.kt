package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = MobiWaveBlue,
    onPrimary = Color.White,
    background = SalesCorpDarkBg,
    onBackground = TextPrimaryDark,
    surface = SalesCorpCardBg,
    onSurface = TextPrimaryDark,
    surfaceVariant = SalesCorpCardBg,
    onSurfaceVariant = TextSecondaryDark,
    error = StatusError,
    secondary = SalesCorpGold,
    tertiary = StatusSuccess
  )

private val LightColorScheme =
  lightColorScheme(
    primary = MobiWaveBlue,
    onPrimary = Color.White,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFE5E7EB),
    onSurfaceVariant = TextSecondaryLight,
    error = StatusError,
    secondary = MobiWaveBlue,
    tertiary = StatusSuccess
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Disable dynamic colors to enforce brand
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
