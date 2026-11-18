package com.example.ruka.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Light only, no dynamic color: brand palette must stay fixed.
private val RukaColorScheme = lightColorScheme(
    primary = Orange,
    onPrimary = White,
    primaryContainer = Peach,
    onPrimaryContainer = Brown,
    secondary = Lime,
    onSecondary = Brown,
    secondaryContainer = LimeLight,
    onSecondaryContainer = Brown,
    tertiary = Yellow,
    onTertiary = Brown,
    tertiaryContainer = YellowLight,
    onTertiaryContainer = Brown,
    background = White,
    onBackground = Brown,
    surface = White,
    onSurface = Brown,
    surfaceVariant = PeachLight,
    onSurfaceVariant = BrownLight,
    outline = GrayBorder,
    error = Red,
    onError = White,
    errorContainer = RedLight,
    onErrorContainer = RedText,
)

@Composable
fun RukaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RukaColorScheme,
        typography = RukaTypography,
        shapes = RukaShapes,
        content = content,
    )
}
