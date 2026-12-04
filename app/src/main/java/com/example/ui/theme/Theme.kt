package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppThemeMode
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.stringsFor

private val DarkColorScheme =
  darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = Color.White,
    secondary = UnlockedGreen,
    onSecondary = Color.Black,
    secondaryContainer = UnlockedGreenContainer,
    onSecondaryContainer = UnlockedGreen,
    tertiary = ElectricBlueGlow,
    error = LockedRed,
    onError = Color.White,
    errorContainer = LockedRedContainer,
    onErrorContainer = LockedRed,
    background = DeepBlack,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = Color(0xFF283048),
  )

private val AmoledColorScheme =
  darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = Color.White,
    secondary = UnlockedGreen,
    onSecondary = Color.Black,
    secondaryContainer = UnlockedGreenContainer,
    onSecondaryContainer = UnlockedGreen,
    tertiary = ElectricBlueGlow,
    error = LockedRed,
    onError = Color.White,
    errorContainer = LockedRedContainer,
    onErrorContainer = LockedRed,
    background = AmoledBlack,
    onBackground = DarkOnSurface,
    surface = AmoledSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = AmoledSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = Color(0xFF1F263A),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBE4FF),
    onPrimaryContainer = DeepNavy,
    secondary = Color(0xFF00A846),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9F7E4),
    onSecondaryContainer = Color(0xFF004D20),
    tertiary = ElectricBlueGlow,
    error = Color(0xFFE11D48),
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E9),
    onErrorContainer = Color(0xFF880E27),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = Color(0xFFCBD5E1),
  )

private val LockGuardShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
  )

@Composable
fun LockGuardTheme(
  themeMode: AppThemeMode = AppThemeMode.DARK,
  language: AppLanguage = AppLanguage.HINGLISH,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when (themeMode) {
      AppThemeMode.DARK -> DarkColorScheme
      AppThemeMode.AMOLED -> AmoledColorScheme
      AppThemeMode.LIGHT -> LightColorScheme
    }

  val isLight = themeMode == AppThemeMode.LIGHT
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = isLight
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = isLight
      }
    }
  }

  CompositionLocalProvider(LocalStrings provides stringsFor(language)) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = LockGuardTypography,
      shapes = LockGuardShapes,
      content = content,
    )
  }
}
