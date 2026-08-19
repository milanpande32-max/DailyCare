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

private val DailyCareLightColorScheme = lightColorScheme(
    primary = PrimaryMint,
    onPrimary = OnPrimaryMint,
    primaryContainer = PrimaryContainerMint,
    onPrimaryContainer = OnPrimaryContainerMint,
    secondary = SecondaryTeal,
    onSecondary = OnSecondaryTeal,
    secondaryContainer = SecondaryContainerTeal,
    onSecondaryContainer = OnSecondaryContainerTeal,
    tertiary = TertiaryCyan,
    onTertiary = OnTertiaryCyan,
    tertiaryContainer = TertiaryContainerCyan,
    onTertiaryContainer = OnTertiaryContainerCyan,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

private val DailyCareDarkColorScheme = darkColorScheme(
    primary = PrimaryMintDark,
    onPrimary = OnPrimaryMintDark,
    primaryContainer = PrimaryContainerMintDark,
    onPrimaryContainer = OnPrimaryContainerMintDark,
    secondary = SecondaryTealDark,
    onSecondary = OnSecondaryTealDark,
    secondaryContainer = SecondaryContainerTealDark,
    onSecondaryContainer = OnSecondaryContainerTealDark,
    tertiary = TertiaryCyanDark,
    onTertiary = OnTertiaryCyanDark,
    tertiaryContainer = TertiaryContainerCyanDark,
    onTertiaryContainer = OnTertiaryContainerCyanDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

@Composable
fun DailyCareTheme(
    darkThemeOverride: Boolean? = null,
    dynamicColor: Boolean = false, // Use our handcrafted serene mint theme for consistency
    content: @Composable () -> Unit
) {
    val isDark = darkThemeOverride ?: isSystemInDarkTheme()
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> DailyCareDarkColorScheme
        else -> DailyCareLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
