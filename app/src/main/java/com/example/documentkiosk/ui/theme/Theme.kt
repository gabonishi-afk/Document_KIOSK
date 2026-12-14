package com.example.documentkiosk.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BrgyDocsObsidianColorScheme = darkColorScheme(
    primary = RacingRed,
    onPrimary = IceGreyBright,
    primaryContainer = RacingRedContainer,
    onPrimaryContainer = RacingRedOnContainer,
    secondary = IceGreyPrimary,
    onSecondary = ObsidianBase,
    secondaryContainer = ObsidianCardHigh,
    onSecondaryContainer = IceGreyBright,
    tertiary = RacingRedBright,
    onTertiary = ObsidianBase,
    tertiaryContainer = RacingRedDeep,
    onTertiaryContainer = IceGreyBright,
    background = ObsidianBase,
    onBackground = IceGreyBright,
    surface = ObsidianSurface,
    onSurface = IceGreyBright,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = IceGreySecondary,
    surfaceContainerLowest = ObsidianBase,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianElevated,
    surfaceContainerHigh = ObsidianCardHigh,
    surfaceContainerHighest = ColorTokens.ObsidianHighest,
    outline = IceGreyOutline,
    outlineVariant = IceGreySubtleBorder,
    error = RacingRedBright,
    onError = ObsidianBase,
    errorContainer = RacingRedContainer,
    onErrorContainer = RacingRedOnContainer
)

private object ColorTokens {
    val ObsidianHighest = androidx.compose.ui.graphics.Color(0xFF2B3342)
}

@Composable
fun DocumentKIOSKTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BrgyDocsObsidianColorScheme,
        typography = Typography,
        content = content
    )
}
