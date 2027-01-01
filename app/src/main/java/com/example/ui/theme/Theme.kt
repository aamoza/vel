package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VelqoraDarkColorScheme = darkColorScheme(
    primary = VelqoraTurquoise,
    onPrimary = DeepSpace,
    primaryContainer = ColorMix.turquoiseContainer,
    onPrimaryContainer = SoftWhite,
    secondary = VelqoraAmber,
    onSecondary = DeepSpace,
    secondaryContainer = ColorMix.amberContainer,
    onSecondaryContainer = SoftWhite,
    tertiary = VelqoraLavender,
    onTertiary = DeepSpace,
    background = DeepSpace,
    onBackground = SoftWhite,
    surface = ObsidianNavy,
    onSurface = SoftWhite,
    surfaceVariant = ElevatedIndigo,
    onSurfaceVariant = MutedBlue,
    outline = CardBorder,
    error = DangerRose,
    onError = SoftWhite
)

private object ColorMix {
    val turquoiseContainer = androidx.compose.ui.graphics.Color(0xFF0F4C5C)
    val amberContainer = androidx.compose.ui.graphics.Color(0xFF5A3E12)
}

val VelqoraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun VelqoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VelqoraDarkColorScheme,
        typography = VelqoraTypography,
        shapes = VelqoraShapes,
        content = content
    )
}
