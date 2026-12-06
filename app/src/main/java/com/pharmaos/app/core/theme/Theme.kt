package com.pharmaos.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val PharmaLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE7F3),
    onPrimaryContainer = NavyDark,
    secondary = SlateBlueSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3ECF5),
    onSecondaryContainer = NavyPrimary,
    tertiary = TealAccent,
    onTertiary = Color.White,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = Color(0xFF064E4D),
    background = SurfaceBackground,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = BorderOutline,
    error = StatusRejectedFg,
    onError = Color.White,
    errorContainer = StatusRejectedBg,
    onErrorContainer = StatusRejectedFg
)

private val PharmaShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp)
)

@Composable
fun PharmaOsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PharmaLightColorScheme,
        typography = PharmaTypography,
        shapes = PharmaShapes,
        content = content
    )
}
