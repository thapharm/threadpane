package com.threadpane.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val ThreadOrange = Color(0xFFFF7657)
val ThreadOrangeSoft = Color(0xFFFFB29F)
val CanvasDark = Color(0xFF090B0C)
val SurfaceDark = Color(0xFF111416)
val SurfaceRaised = Color(0xFF171A1D)
val OutlineDark = Color(0xFF303438)

private val DarkColors = darkColorScheme(
    primary = ThreadOrange,
    onPrimary = Color(0xFF2E0800),
    primaryContainer = Color(0xFF4D1B10),
    onPrimaryContainer = Color(0xFFFFDAD1),
    secondary = Color(0xFFC9C5C1),
    background = CanvasDark,
    onBackground = Color(0xFFF2EFED),
    surface = SurfaceDark,
    onSurface = Color(0xFFF2EFED),
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = Color(0xFFC9C5C1),
    outline = OutlineDark,
)

private val LightColors = lightColorScheme(
    primary = Color(0xFFB52F10),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD1),
    onPrimaryContainer = Color(0xFF3C0800),
    background = Color(0xFFFFF8F6),
    onBackground = Color(0xFF241A17),
    surface = Color(0xFFFFF8F6),
    onSurface = Color(0xFF241A17),
    surfaceVariant = Color(0xFFF7E4DE),
    onSurfaceVariant = Color(0xFF56423D),
    outline = Color(0xFF8B716A),
)

@Composable
fun ThreadPaneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        val window = (view.context as Activity).window
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme && Build.VERSION.SDK_INT >= 26
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ThreadPaneTypography,
        content = content,
    )
}
