package com.example.bookbuddy.ui.theme

import android.app.Activity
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

// ============================================================================
// COLOR SCHEME DEFINITIONS
// ============================================================================

private val DarkColorScheme = darkColorScheme(
    primary = BabyRedBright,
    onPrimary = WineRedDeep,
    background = WineRedDeep,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    primaryContainer = Color(0xFF5A1019),
    onPrimaryContainer = BabyRedBright
)

private val LightColorScheme = lightColorScheme(
    primary = WineRedDark,
    onPrimary = Color.White,
    background = BabyRedLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    primaryContainer = Color(0xFFE8D2D5),
    onPrimaryContainer = WineRedDark
)

@Composable
fun BookBuddyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set dynamicColor to false so our custom Blood Red / Wine Red theme is always applied
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
