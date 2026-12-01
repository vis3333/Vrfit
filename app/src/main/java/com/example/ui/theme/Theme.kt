package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

enum class VRfitThemeMode(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val previewBg: Color,
    val previewSurface: Color,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val isLight: Boolean
) {
    MODERN_DARK(
        id = "modern_dark",
        displayName = "Modern Dark",
        subtitle = "Sleek charcoal & crisp emerald",
        previewBg = ModernDarkBg,
        previewSurface = ModernDarkSurface,
        previewPrimary = ModernDarkPrimary,
        previewSecondary = ModernDarkSecondary,
        isLight = false
    ),
    CYBERPUNK(
        id = "cyberpunk",
        displayName = "Cyberpunk",
        subtitle = "Pitch black, electric yellow & magenta",
        previewBg = CyberBg,
        previewSurface = CyberSurface,
        previewPrimary = CyberPrimary,
        previewSecondary = CyberSecondary,
        isLight = false
    ),
    NEON_SYNTHWAVE(
        id = "neon_synthwave",
        displayName = "Neon Synthwave",
        subtitle = "Violet-navy, glowing cyan & neon purple",
        previewBg = SynthBg,
        previewSurface = SynthSurface,
        previewPrimary = SynthPrimary,
        previewSecondary = SynthSecondary,
        isLight = false
    ),
    MINIMAL_LIGHT(
        id = "minimal_light",
        displayName = "Minimal Light",
        subtitle = "Off-white canvas, ink black & hairlines",
        previewBg = MinimalBg,
        previewSurface = MinimalSurface,
        previewPrimary = MinimalPrimary,
        previewSecondary = MinimalTertiary,
        isLight = true
    ),
    CLASSIC_IRON(
        id = "classic_iron",
        displayName = "Classic Iron",
        subtitle = "Warm slate, brushed steel & crimson",
        previewBg = IronBg,
        previewSurface = IronSurface,
        previewPrimary = IronPrimary,
        previewSecondary = IronSecondary,
        isLight = false
    );

    companion object {
        fun fromId(id: String?): VRfitThemeMode =
            entries.firstOrNull { it.id == id } ?: MODERN_DARK
    }
}

@Immutable
data class VRfitThemeExtras(
    val mode: VRfitThemeMode,
    val cardBorderColor: Color,
    val cardBorderWidth: Dp,
    val glowAccent: Color,
    val isLight: Boolean,
    val heatmapEmpty: Color,
    val heatmapLevels: List<Color>,
    val muscleBaseFill: Color,
    val muscleStroke: Color,
    val numericStyle: TextStyle
)

val LocalVRfitExtras = staticCompositionLocalOf {
    buildExtras(VRfitThemeMode.MODERN_DARK)
}

private fun buildColorScheme(mode: VRfitThemeMode): ColorScheme = when (mode) {
    VRfitThemeMode.MODERN_DARK -> darkColorScheme(
        primary = ModernDarkPrimary,
        onPrimary = ModernDarkOnPrimary,
        primaryContainer = Color(0xFF0D3D2E),
        onPrimaryContainer = Color(0xFFA7F3D0),
        secondary = ModernDarkSecondary,
        onSecondary = ModernDarkOnPrimary,
        secondaryContainer = Color(0xFF16352C),
        onSecondaryContainer = Color(0xFFD1FAE5),
        tertiary = ModernDarkTertiary,
        onTertiary = Color(0xFF082F49),
        background = ModernDarkBg,
        onBackground = ModernDarkText,
        surface = ModernDarkSurface,
        onSurface = ModernDarkText,
        surfaceVariant = ModernDarkSurfaceVariant,
        onSurfaceVariant = ModernDarkMuted,
        outline = ModernDarkOutline,
        outlineVariant = Color(0xFF262A30),
        error = FailureRed,
        onError = Color.White
    )

    VRfitThemeMode.CYBERPUNK -> darkColorScheme(
        primary = CyberPrimary,
        onPrimary = CyberOnPrimary,
        primaryContainer = Color(0xFF322E00),
        onPrimaryContainer = CyberPrimary,
        secondary = CyberSecondary,
        onSecondary = CyberOnSecondary,
        secondaryContainer = Color(0xFF3D0C1D),
        onSecondaryContainer = Color(0xFFFFB3C9),
        tertiary = CyberTertiary,
        onTertiary = Color(0xFF041C20),
        background = CyberBg,
        onBackground = CyberText,
        surface = CyberSurface,
        onSurface = CyberText,
        surfaceVariant = CyberSurfaceVariant,
        onSurfaceVariant = CyberMuted,
        outline = CyberOutline,
        outlineVariant = Color(0x33FF2A6D),
        error = CyberSecondary,
        onError = Color.White
    )

    VRfitThemeMode.NEON_SYNTHWAVE -> darkColorScheme(
        primary = SynthPrimary,
        onPrimary = SynthOnPrimary,
        primaryContainer = Color(0xFF0A3838),
        onPrimaryContainer = SynthPrimary,
        secondary = SynthSecondary,
        onSecondary = SynthOnSecondary,
        secondaryContainer = Color(0xFF3E1145),
        onSecondaryContainer = Color(0xFFF3B3F0),
        tertiary = SynthTertiary,
        onTertiary = Color.White,
        background = SynthBg,
        onBackground = SynthText,
        surface = SynthSurface,
        onSurface = SynthText,
        surfaceVariant = SynthSurfaceVariant,
        onSurfaceVariant = SynthMuted,
        outline = SynthOutline,
        outlineVariant = Color(0x44B5179E),
        error = SynthTertiary,
        onError = Color.White
    )

    VRfitThemeMode.MINIMAL_LIGHT -> lightColorScheme(
        primary = MinimalPrimary,
        onPrimary = MinimalOnPrimary,
        primaryContainer = Color(0xFFE5E7EB),
        onPrimaryContainer = MinimalPrimary,
        secondary = MinimalSecondary,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFEDEDEF),
        onSecondaryContainer = MinimalPrimary,
        tertiary = MinimalTertiary,
        onTertiary = Color.White,
        background = MinimalBg,
        onBackground = MinimalText,
        surface = MinimalSurface,
        onSurface = MinimalText,
        surfaceVariant = MinimalSurfaceVariant,
        onSurfaceVariant = MinimalMuted,
        outline = MinimalOutline,
        outlineVariant = Color(0xFFECEEF1),
        error = FailureRed,
        onError = Color.White
    )

    VRfitThemeMode.CLASSIC_IRON -> darkColorScheme(
        primary = IronPrimary,
        onPrimary = IronOnPrimary,
        primaryContainer = Color(0xFF451212),
        onPrimaryContainer = Color(0xFFFECACA),
        secondary = IronSecondary,
        onSecondary = IronOnSecondary,
        secondaryContainer = Color(0xFF422607),
        onSecondaryContainer = Color(0xFFFDE68A),
        tertiary = IronTertiary,
        onTertiary = IronBg,
        background = IronBg,
        onBackground = IronText,
        surface = IronSurface,
        onSurface = IronText,
        surfaceVariant = IronSurfaceVariant,
        onSurfaceVariant = IronMuted,
        outline = IronOutline,
        outlineVariant = Color(0xFF3A3532),
        error = Color(0xFFF87171),
        onError = IronBg
    )
}

private fun buildShapes(mode: VRfitThemeMode): Shapes = when (mode) {
    VRfitThemeMode.CYBERPUNK -> Shapes(
        extraSmall = CutCornerShape(2.dp),
        small = CutCornerShape(4.dp),
        medium = CutCornerShape(6.dp),
        large = CutCornerShape(8.dp),
        extraLarge = CutCornerShape(10.dp)
    )
    VRfitThemeMode.NEON_SYNTHWAVE -> Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge = RoundedCornerShape(22.dp)
    )
    VRfitThemeMode.MINIMAL_LIGHT -> Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(10.dp),
        large = RoundedCornerShape(12.dp),
        extraLarge = RoundedCornerShape(18.dp)
    )
    VRfitThemeMode.CLASSIC_IRON -> Shapes(
        extraSmall = RoundedCornerShape(3.dp),
        small = RoundedCornerShape(6.dp),
        medium = RoundedCornerShape(8.dp),
        large = RoundedCornerShape(12.dp),
        extraLarge = RoundedCornerShape(16.dp)
    )
    VRfitThemeMode.MODERN_DARK -> Shapes(
        extraSmall = RoundedCornerShape(6.dp),
        small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(20.dp),
        extraLarge = RoundedCornerShape(26.dp)
    )
}

private fun buildTypographyForMode(mode: VRfitThemeMode): Typography = when (mode) {
    VRfitThemeMode.CYBERPUNK -> buildVRfitTypography(
        displayFont = JetBrainsMonoFamily,
        bodyFont = SpaceGroteskFamily,
        letterSpacingOffset = 0.5f
    )
    VRfitThemeMode.NEON_SYNTHWAVE -> buildVRfitTypography(
        displayFont = SpaceGroteskFamily,
        bodyFont = InterFamily,
        letterSpacingOffset = 0.2f
    )
    VRfitThemeMode.MINIMAL_LIGHT -> buildVRfitTypography(
        displayFont = InterFamily,
        bodyFont = InterFamily,
        letterSpacingOffset = -0.1f
    )
    VRfitThemeMode.CLASSIC_IRON -> buildVRfitTypography(
        displayFont = OswaldFamily,
        bodyFont = InterFamily,
        letterSpacingOffset = 0.4f
    )
    VRfitThemeMode.MODERN_DARK -> buildVRfitTypography(
        displayFont = SpaceGroteskFamily,
        bodyFont = InterFamily
    )
}

private fun buildExtras(mode: VRfitThemeMode): VRfitThemeExtras = when (mode) {
    VRfitThemeMode.MODERN_DARK -> VRfitThemeExtras(
        mode = mode,
        cardBorderColor = ModernDarkOutline,
        cardBorderWidth = 1.dp,
        glowAccent = ModernDarkPrimary,
        isLight = false,
        heatmapEmpty = Color(0xFF1F2329),
        heatmapLevels = listOf(
            Color(0xFF0E4429),
            Color(0xFF006D32),
            Color(0xFF10B981),
            Color(0xFF34D399)
        ),
        muscleBaseFill = Color(0xFF2A2E37),
        muscleStroke = Color(0xFF424856),
        numericStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    )
    VRfitThemeMode.CYBERPUNK -> VRfitThemeExtras(
        mode = mode,
        cardBorderColor = Color(0x77FCE803),
        cardBorderWidth = 1.dp,
        glowAccent = CyberSecondary,
        isLight = false,
        heatmapEmpty = Color(0xFF171A26),
        heatmapLevels = listOf(
            Color(0xFF4D4604),
            Color(0xFF9C8D03),
            Color(0xFFFCE803),
            Color(0xFFFF2A6D)
        ),
        muscleBaseFill = Color(0xFF1C2032),
        muscleStroke = Color(0xFF3A4161),
        numericStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            letterSpacing = 0.8.sp
        )
    )
    VRfitThemeMode.NEON_SYNTHWAVE -> VRfitThemeExtras(
        mode = mode,
        cardBorderColor = Color(0x7000F5D4),
        cardBorderWidth = 1.dp,
        glowAccent = SynthPrimary,
        isLight = false,
        heatmapEmpty = Color(0xFF211647),
        heatmapLevels = listOf(
            Color(0xFF5A189A),
            Color(0xFFB5179E),
            Color(0xFF00B4D8),
            Color(0xFF00F5D4)
        ),
        muscleBaseFill = Color(0xFF2A1D54),
        muscleStroke = Color(0xFF543C96),
        numericStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            letterSpacing = 0.4.sp
        )
    )
    VRfitThemeMode.MINIMAL_LIGHT -> VRfitThemeExtras(
        mode = mode,
        cardBorderColor = MinimalOutline,
        cardBorderWidth = 1.dp,
        glowAccent = MinimalTertiary,
        isLight = true,
        heatmapEmpty = Color(0xFFECEEF1),
        heatmapLevels = listOf(
            Color(0xFFC7CCD4),
            Color(0xFF8B93A1),
            Color(0xFF4B5563),
            Color(0xFF111111)
        ),
        muscleBaseFill = Color(0xFFE5E7EB),
        muscleStroke = Color(0xFF9CA3AF),
        numericStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )
    )
    VRfitThemeMode.CLASSIC_IRON -> VRfitThemeExtras(
        mode = mode,
        cardBorderColor = Color(0xFF4A443F),
        cardBorderWidth = 1.dp,
        glowAccent = IronSecondary,
        isLight = false,
        heatmapEmpty = Color(0xFF2E2A28),
        heatmapLevels = listOf(
            Color(0xFF5C1E1E),
            Color(0xFF991B1B),
            Color(0xFFDC2626),
            Color(0xFFD97706)
        ),
        muscleBaseFill = Color(0xFF3A3532),
        muscleStroke = Color(0xFF57534E),
        numericStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    )
}

@Composable
fun VRfitTheme(
    themeMode: VRfitThemeMode = VRfitThemeMode.MODERN_DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = buildColorScheme(themeMode)
    val shapes = buildShapes(themeMode)
    val typography = buildTypographyForMode(themeMode)
    val extras = buildExtras(themeMode)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = Color.Transparent.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = Color.Transparent.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = themeMode.isLight
                insetsController.isAppearanceLightNavigationBars = themeMode.isLight
            }
        }
    }

    CompositionLocalProvider(LocalVRfitExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = shapes,
            typography = typography,
            content = content
        )
    }
}
