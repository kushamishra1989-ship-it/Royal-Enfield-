package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RoyalDarkColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = InkOnGold,
    primaryContainer = GoldHairline,
    onPrimaryContainer = ChampagneGold,
    secondary = EmeraldGlow,
    onSecondary = InkOnGold,
    secondaryContainer = EmeraldVelvet,
    onSecondaryContainer = IvoryText,
    tertiary = SapphireAccent,
    onTertiary = IvoryText,
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = DeepNavySurface,
    onSurface = IvoryText,
    surfaceVariant = SlateCardSurface,
    onSurfaceVariant = MutedSilver,
    outline = HairlineOutline,
    outlineVariant = GoldHairline,
    error = CrimsonAccent,
    onError = IvoryText,
    errorContainer = CrimsonDeep,
    onErrorContainer = CrimsonAccent
)

val RoyalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RoyalCrestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RoyalDarkColorScheme,
        typography = RoyalTypography,
        shapes = RoyalShapes,
        content = content
    )
}
