package com.ium.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val IumColorScheme = lightColorScheme(
    primary = IumBrand,
    onPrimary = IumBackground,
    primaryContainer = IumBrandSoft,
    onPrimaryContainer = IumBrand,
    background = IumBackground,
    onBackground = IumTextPrimary,
    surface = IumSurface,
    onSurface = IumTextPrimary,
    surfaceVariant = IumSurfaceMuted,
    onSurfaceVariant = IumTextSecondary,
    outline = IumBorderSubtle,
    error = IumError,
)

@Composable
fun IumTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IumColorScheme,
        typography = IumTypography,
        content = content,
    )
}
