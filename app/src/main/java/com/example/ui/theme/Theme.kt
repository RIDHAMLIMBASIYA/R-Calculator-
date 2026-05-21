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
    primary = CyberPink,
    secondary = CyberCyan,
    tertiary = CyberYellow,
    background = CyberDarkPurple,
    surface = CyberPanelBg,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    onSecondary = androidx.compose.ui.graphics.Color.Black,
    onBackground = CyberTextOnDark,
    onSurface = CyberTextOnDark
  )

private val LightColorScheme = DarkColorScheme // Force dark cyberpunk look for immersive anime style

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // default to highly aesthetic dark anime theme
  dynamicColor: Boolean = false, // disable dynamic colors to preserve our hand-crafted neon style
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else DarkColorScheme // Force dark theme for neon glowing pop

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
