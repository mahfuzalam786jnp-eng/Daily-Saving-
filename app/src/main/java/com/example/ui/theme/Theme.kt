package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimaryBlue,
    onPrimary = BrandPureWhite,
    primaryContainer = BrandIceBlue,
    onPrimaryContainer = BrandRoyalBlue,
    secondary = BrandAzure,
    onSecondary = BrandPureWhite,
    secondaryContainer = ColorTokens.LightSecondaryContainer,
    onSecondaryContainer = BrandRoyalBlue,
    tertiary = SuccessEmerald,
    onTertiary = BrandPureWhite,
    tertiaryContainer = SuccessSoft,
    onTertiaryContainer = SuccessEmerald,
    background = BrandSurfaceTint,
    onBackground = SlateInk,
    surface = BrandPureWhite,
    onSurface = SlateInk,
    surfaceVariant = BrandIceBlue,
    onSurfaceVariant = SlateMuted,
    outline = SlateBorder,
    outlineVariant = ColorTokens.LightOutlineVariant,
    error = ErrorCrimson,
    onError = BrandPureWhite,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorCrimson,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = BrandRoyalBlue,
    onPrimaryContainer = BrandPureWhite,
    secondary = BrandSkyBlue,
    onSecondary = DarkOnPrimary,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = SuccessEmerald,
    onTertiary = BrandPureWhite,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = ColorTokens.DarkOutline,
    error = ErrorCrimson,
    onError = BrandPureWhite,
)

private object ColorTokens {
    val LightSecondaryContainer = androidx.compose.ui.graphics.Color(0xFFDCEBFF)
    val LightOutlineVariant = androidx.compose.ui.graphics.Color(0xFFE6EEF9)
    val DarkOutline = androidx.compose.ui.graphics.Color(0xFF284170)
}

val DailySavingShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DailySavingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DailySavingShapes,
        content = content
    )
}
