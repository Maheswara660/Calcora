package com.maheswara660.calcora.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.maheswara660.calcora.settings.Config

enum class ThemeConfig {
    SYSTEM, LIGHT, DARK, AMOLED
}

@Composable
fun CalcoraTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val isAmoled = Config.theme == ThemeConfig.AMOLED
    val darkTheme = when (Config.theme) {
        ThemeConfig.LIGHT -> false
        ThemeConfig.DARK -> true
        ThemeConfig.AMOLED -> true
        ThemeConfig.SYSTEM -> isSystemInDarkTheme()
    }

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as android.app.Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    /* Reverted to system default colors as requested */

    val colorScheme = when {
        // Material You (Dynamic)
        Config.accentColorIndex == -1 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        // Custom Accents
        Config.accentColorIndex >= 0 && Config.accentColorIndex < CustomAccents.size -> {
            val accent = CustomAccents[Config.accentColorIndex]
            if (darkTheme) {
                darkColorScheme(
                    primary = accent.primary,
                    secondary = accent.secondary,
                    surface = if (isAmoled) Color.Black else Color(0xFF1A1C1E),
                    background = if (isAmoled) Color.Black else Color(0xFF1A1C1E),
                    surfaceVariant = if (isAmoled) Color(0xFF2D2D2D) else Color(0xFF3F474E)
                )
            } else {
                lightColorScheme(
                    primary = accent.primary,
                    secondary = accent.secondary,
                    surface = Color(0xFFFDFBFF),
                    background = Color(0xFFFDFBFF),
                    surfaceVariant = Color(0xFFE1E2EC)
                )
            }
        }
        // Default Teal Theme
        else -> {
            if (darkTheme) {
                darkColorScheme(
                    primary = TealPrimary,
                    secondary = TealSecondary,
                    surface = if (isAmoled) Color.Black else Color(0xFF1A1C1E),
                    background = if (isAmoled) Color.Black else Color(0xFF1A1C1E),
                    surfaceVariant = if (isAmoled) Color(0xFF2D2D2D) else Color(0xFF3F474E)
                )
            } else {
                lightColorScheme(
                    primary = TealPrimary,
                    secondary = TealSecondary,
                    surface = Color(0xFFFDFBFF),
                    background = Color(0xFFFDFBFF),
                    surfaceVariant = Color(0xFFE1E2EC)
                )
            }
        }
    }

    // Adjusting colors for AMOLED manually if dynamic colors are used
    val finalColorScheme = if (isAmoled) {
        colorScheme.copy(
            surface = Color.Black,
            background = Color.Black,
            surfaceContainer = Color.Black,
            surfaceContainerLow = Color.Black,
            surfaceContainerHigh = Color(0xFF1A1A1A),
            surfaceContainerLowest = Color.Black
        )
    } else colorScheme

    MaterialTheme(
        colorScheme = finalColorScheme,
        typography = Typography,
        content = content
    )
}