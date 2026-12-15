package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage

private val LuxuryDarkColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = PureWhite,
    primaryContainer = ColorContainerViolet,
    onPrimaryContainer = LuminousViolet,
    secondary = CyberBlue,
    onSecondary = PureWhite,
    secondaryContainer = ElevatedCharcoal,
    onSecondaryContainer = NeonCyan,
    tertiary = NeonCyan,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CharcoalSurface,
    onSurface = PureWhite,
    surfaceVariant = ElevatedCharcoal,
    onSurfaceVariant = MutedSilver,
    outline = GlassBorder,
    outlineVariant = SubtleGlassBorder,
    error = CrimsonError,
    onError = PureWhite
)

private val ColorContainerViolet
    get() = androidx.compose.ui.graphics.Color(0xFF2E1E5C)

private val StudioShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun AIImageToVideoProTheme(
    language: AppLanguage = AppLanguage.AR,
    content: @Composable () -> Unit
) {
    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = LuxuryDarkColorScheme,
            typography = buildAppTypography(isArabic = language == AppLanguage.AR),
            shapes = StudioShapes,
            content = content
        )
    }
}
