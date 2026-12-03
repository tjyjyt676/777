package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

@Immutable
data class KrinzhExtendedColors(
    val sage: Color,
    val sageContainer: Color,
    val peach: Color,
    val peachContainer: Color,
    val lavender: Color,
    val lavenderContainer: Color,
    val cardShadow: Color,
    val mutedText: Color,
    val isDark: Boolean
)

val LocalKrinzhColors = staticCompositionLocalOf {
    KrinzhExtendedColors(
        sage = SageAccentLight,
        sageContainer = SageContainerLight,
        peach = PeachHoneyLight,
        peachContainer = PeachContainerLight,
        lavender = LavenderAccentLight,
        lavenderContainer = LavenderContainerLight,
        cardShadow = Color(0x187C6D9E),
        mutedText = PlumMutedLight,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = LavenderAccentLight,
    onPrimary = Color.White,
    primaryContainer = LavenderContainerLight,
    onPrimaryContainer = PlumTextLight,
    secondary = SageAccentLight,
    onSecondary = Color.White,
    secondaryContainer = SageContainerLight,
    onSecondaryContainer = PlumTextLight,
    tertiary = PeachHoneyLight,
    onTertiary = Color.White,
    tertiaryContainer = PeachContainerLight,
    onTertiaryContainer = PlumTextLight,
    background = SilkBackgroundLight,
    onBackground = PlumTextLight,
    surface = SilkSurfaceLight,
    onSurface = PlumTextLight,
    surfaceVariant = SilkSurfaceVariantLight,
    onSurfaceVariant = PlumMutedLight,
    outline = SilkOutlineLight,
    outlineVariant = SilkOutlineLight,
    error = SoftRoseErrorLight,
    onError = Color.White,
    errorContainer = SoftRoseContainerLight,
    onErrorContainer = SoftRoseErrorLight
)

private val DarkColorScheme = darkColorScheme(
    primary = LavenderAccentDark,
    onPrimary = Color(0xFF1B1A24),
    primaryContainer = LavenderContainerDark,
    onPrimaryContainer = CreamTextDark,
    secondary = SageAccentDark,
    onSecondary = Color(0xFF162421),
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = CreamTextDark,
    tertiary = WarmSandDark,
    onTertiary = Color(0xFF2B2014),
    tertiaryContainer = WarmSandContainerDark,
    onTertiaryContainer = CreamTextDark,
    background = CashmereBackgroundDark,
    onBackground = CreamTextDark,
    surface = CashmereSurfaceDark,
    onSurface = CreamTextDark,
    surfaceVariant = CashmereSurfaceVariantDark,
    onSurfaceVariant = CreamMutedDark,
    outline = CashmereOutlineDark,
    outlineVariant = CashmereOutlineDark,
    error = SoftRoseErrorDark,
    onError = Color(0xFF2B1216),
    errorContainer = SoftRoseContainerDark,
    onErrorContainer = SoftRoseErrorDark
)

val KrinzhShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun KrinzhCrmTheme(
    darkTheme: Boolean = false,
    userFontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        KrinzhExtendedColors(
            sage = SageAccentDark,
            sageContainer = SageContainerDark,
            peach = WarmSandDark,
            peachContainer = WarmSandContainerDark,
            lavender = LavenderAccentDark,
            lavenderContainer = LavenderContainerDark,
            cardShadow = Color(0x440B0A12),
            mutedText = CreamMutedDark,
            isDark = true
        )
    } else {
        KrinzhExtendedColors(
            sage = SageAccentLight,
            sageContainer = SageContainerLight,
            peach = PeachHoneyLight,
            peachContainer = PeachContainerLight,
            lavender = LavenderAccentLight,
            lavenderContainer = LavenderContainerLight,
            cardShadow = Color(0x1F7C6D9E),
            mutedText = PlumMutedLight,
            isDark = false
        )
    }

    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = (currentDensity.fontScale * userFontScale).coerceIn(0.85f, 1.55f)
    )

    CompositionLocalProvider(
        LocalKrinzhColors provides extendedColors,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KrinzhTypography,
            shapes = KrinzhShapes,
            content = content
        )
    }
}
