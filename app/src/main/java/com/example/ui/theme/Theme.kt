package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ObsidianColorScheme = darkColorScheme(
    primary = CyanElectric,
    onPrimary = OnCyanDark,
    primaryContainer = CyanContainerDark,
    onPrimaryContainer = OnCyanContainerDark,
    secondary = AmberPrecision,
    onSecondary = OnAmberDark,
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = OnAmberContainerDark,
    tertiary = VioletMath,
    onTertiary = OnVioletDark,
    tertiaryContainer = VioletContainerDark,
    onTertiaryContainer = OnVioletContainerDark,
    error = RoseErrorDark,
    onError = OnRoseErrorDark,
    errorContainer = RoseContainerDark,
    onErrorContainer = OnRoseContainerDark,
    background = ObsidianBackground,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceContainer,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianSurfaceLowest,
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

private val DraftingIvoryColorScheme = lightColorScheme(
    primary = CeruleanLight,
    onPrimary = OnCeruleanLight,
    primaryContainer = CeruleanContainerLight,
    onPrimaryContainer = OnCeruleanContainerLight,
    secondary = BurnishedAmberLight,
    onSecondary = OnAmberLight,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = OnAmberContainerLight,
    tertiary = DeepVioletLight,
    onTertiary = OnVioletLight,
    tertiaryContainer = VioletContainerLight,
    onTertiaryContainer = OnVioletContainerLight,
    error = RoseErrorLight,
    onError = OnRoseErrorLight,
    errorContainer = RoseContainerLight,
    onErrorContainer = OnRoseContainerLight,
    background = IvoryBackground,
    onBackground = TextPrimaryLight,
    surface = IvorySurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = IvorySurfaceContainer,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = IvorySurfaceLowest,
    surfaceContainerLow = IvorySurfaceLow,
    surfaceContainer = IvorySurfaceContainer,
    surfaceContainerHigh = IvorySurfaceHigh,
    surfaceContainerHighest = IvorySurfaceHighest,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

val SigmaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SigmaCalcTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ObsidianColorScheme else DraftingIvoryColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SigmaTypography,
        shapes = SigmaShapes,
        content = content
    )
}
