package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DeadSignalColorScheme = darkColorScheme(
    primary = PhosphorAmber,
    onPrimary = InkBlack,
    primaryContainer = AmberDimContainer,
    onPrimaryContainer = PhosphorAmberGlow,
    secondary = SignalJade,
    onSecondary = InkBlack,
    secondaryContainer = JadeDimContainer,
    onSecondaryContainer = SignalJade,
    tertiary = ColdSignalBlue,
    onTertiary = InkBlack,
    error = HazardCrimson,
    onError = PhosphorCream,
    errorContainer = CrimsonDimContainer,
    onErrorContainer = HazardCrimson,
    background = ObsidianVoid,
    onBackground = PhosphorCream,
    surface = BunkerSurface,
    onSurface = PhosphorCream,
    surfaceVariant = GunmetalPanel,
    onSurfaceVariant = StencilSlate,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = BunkerSurface,
    surfaceContainer = GunmetalPanel,
    surfaceContainerHigh = RaisedSteel,
    surfaceContainerHighest = BezelHairline,
    outline = BezelHairline,
    outlineVariant = BezelBright
)

val DeadSignalShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun DeadSignalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DeadSignalColorScheme,
        typography = DeadSignalTypography,
        shapes = DeadSignalShapes,
        content = content
    )
}
