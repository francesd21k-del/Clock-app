package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = NeonCyan,
    secondary = NeonEmerald,
    tertiary = NeonCoral,
    background = SpaceBlack,
    surface = DarkSurface,
    surfaceVariant = DarkCard,
    onPrimary = SpaceBlack,
    onSecondary = SpaceBlack,
    onTertiary = SpaceBlack,
    onBackground = BrightWhite,
    onSurface = BrightWhite,
    onSurfaceVariant = MutedText
  )

private val LightColorScheme =
  darkColorScheme( // Clock apps look much better as dark, so we also default light mode to a very pleasant night-friendly dark theme
    primary = NeonCyan,
    secondary = NeonEmerald,
    tertiary = NeonCoral,
    background = SpaceBlack,
    surface = DarkSurface,
    surfaceVariant = DarkCard,
    onPrimary = SpaceBlack,
    onSecondary = SpaceBlack,
    onTertiary = SpaceBlack,
    onBackground = BrightWhite,
    onSurface = BrightWhite,
    onSurfaceVariant = MutedText
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
