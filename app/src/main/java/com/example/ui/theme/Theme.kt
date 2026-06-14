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
    primary = FieryOrange,
    secondary = SteelGray,
    tertiary = MintGreen,
    background = DeepCharcoal,
    surface = LightCharcoal,
    onPrimary = PureWhite,
    onSecondary = PureWhite,
    onTertiary = PureWhite,
    onBackground = OffWhite,
    onSurface = OffWhite
  )

private val LightColorScheme =
  lightColorScheme(
    primary = FieryOrange,
    secondary = DeepCharcoal,
    tertiary = MintGreen,
    background = OffWhite,
    surface = PureWhite,
    onPrimary = PureWhite,
    onSecondary = OffWhite,
    onTertiary = PureWhite,
    onBackground = DeepCharcoal,
    onSurface = DeepCharcoal
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is disabled to maintain our handcrafted branding
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  if (!ThemeConfig.isInitialized) {
    ThemeConfig.isDarkMode = darkTheme
    ThemeConfig.isInitialized = true
  }

  val activeDarkMode = ThemeConfig.isDarkMode
  val colorScheme = if (activeDarkMode) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
