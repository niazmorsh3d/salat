package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.unit.dp
import com.example.domain.model.ThemePreference

@Immutable
data class AwqatColors(
    val isDark: Boolean,
    val outerBg: Color,
    val shellBg: Color,
    val cardBg: Color,
    val cardDeepBg: Color,
    val elevatedBg: Color,
    val border: Color,
    val trackBg: Color,
    val radialAccent1: Color,
    val radialAccent2: Color,
    val radialTopGlow: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentDeep: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color
)

val DeepNavyAwqatColors = AwqatColors(
    isDark = true,
    outerBg = NavyOuterBase,
    shellBg = NavyBase,
    cardBg = NavyCard,
    cardDeepBg = NavyDeep,
    elevatedBg = NavyElevated,
    border = NavyBorder,
    trackBg = NavyTrack,
    radialAccent1 = GlowCyan,
    radialAccent2 = NavyRadialBlue,
    radialTopGlow = GlowCyan,
    accent = GlowCyan,
    accentSoft = CyanSoft,
    accentDeep = CyanDeep,
    onAccent = NavyBase,
    textPrimary = TextOnNavy,
    textSecondary = TextSlateLight,
    textMuted = TextSlateMuted
)

val BlackAwqatColors = AwqatColors(
    isDark = true,
    outerBg = BlackOuterBase,
    shellBg = BlackShellBase,
    cardBg = BlackCard,
    cardDeepBg = BlackDeep,
    elevatedBg = BlackElevated,
    border = BlackBorder,
    trackBg = BlackTrack,
    radialAccent1 = GlowCyan,
    radialAccent2 = BlackRadialAccent,
    radialTopGlow = GlowCyan,
    accent = GlowCyan,
    accentSoft = CyanSoft,
    accentDeep = CyanDeep,
    onAccent = BlackOuterBase,
    textPrimary = TextOnNavy,
    textSecondary = TextSlateLight,
    textMuted = TextSlateMuted
)

val DarkTealAwqatColors = AwqatColors(
    isDark = true,
    outerBg = TealOuterBase,
    shellBg = TealShellBase,
    cardBg = TealCard,
    cardDeepBg = TealDeep,
    elevatedBg = TealElevated,
    border = TealBorder,
    trackBg = TealTrack,
    radialAccent1 = TealGlowAccent,
    radialAccent2 = TealRadialDeep,
    radialTopGlow = TealGlowAccent,
    accent = TealGlowAccent,
    accentSoft = TealGlowSoft,
    accentDeep = TealGlowDeep,
    onAccent = TealOuterBase,
    textPrimary = TextOnTeal,
    textSecondary = TextTealSecondary,
    textMuted = TextTealMuted
)

val DarkPurpleAwqatColors = AwqatColors(
    isDark = true,
    outerBg = PurpleOuterBase,
    shellBg = PurpleShellBase,
    cardBg = PurpleCard,
    cardDeepBg = PurpleDeep,
    elevatedBg = PurpleElevated,
    border = PurpleBorder,
    trackBg = PurpleTrack,
    radialAccent1 = PurpleGlowAccent,
    radialAccent2 = PurpleRadialDeep,
    radialTopGlow = PurpleGlowAccent,
    accent = PurpleGlowAccent,
    accentSoft = PurpleGlowSoft,
    accentDeep = PurpleGlowDeep,
    onAccent = PurpleOuterBase,
    textPrimary = TextOnPurple,
    textSecondary = TextPurpleSecondary,
    textMuted = TextPurpleMuted
)

val LightAwqatColors = AwqatColors(
    isDark = false,
    outerBg = MistBackgroundLight,
    shellBg = MistBackgroundLight,
    cardBg = MistSurfaceLight,
    cardDeepBg = MistSurfaceVariantLight,
    elevatedBg = MistSurfaceVariantLight,
    border = OutlineLight,
    trackBg = MistSurfaceVariantLight,
    radialAccent1 = Color.Transparent,
    radialAccent2 = Color.Transparent,
    radialTopGlow = Color.Transparent,
    accent = NavyPrimaryLight,
    accentSoft = CyanAccentLight,
    accentDeep = NavyPrimaryLight,
    onAccent = Color.White,
    textPrimary = InkOnSurfaceLight,
    textSecondary = InkOnSurfaceLight,
    textMuted = InkMutedLight
)

val LocalAwqatColors = staticCompositionLocalOf { BlackAwqatColors }

private val LightM3Colors = lightColorScheme(
    primary = NavyPrimaryLight,
    onPrimary = OnNavyLight,
    primaryContainer = CyanContainerLight,
    onPrimaryContainer = OnCyanContainerLight,
    secondary = CyanAccentLight,
    onSecondary = Color.White,
    secondaryContainer = CyanContainerLight,
    onSecondaryContainer = OnCyanContainerLight,
    background = MistBackgroundLight,
    onBackground = InkOnSurfaceLight,
    surface = MistSurfaceLight,
    onSurface = InkOnSurfaceLight,
    surfaceVariant = MistSurfaceVariantLight,
    onSurfaceVariant = InkMutedLight,
    outline = OutlineLight
)

private val DeepNavyM3Colors = darkColorScheme(
    primary = GlowCyan,
    onPrimary = NavyBase,
    primaryContainer = NavyElevated,
    onPrimaryContainer = CyanSoft,
    secondary = CyanSoft,
    onSecondary = NavyBase,
    secondaryContainer = NavyCard,
    onSecondaryContainer = TextOnNavy,
    background = NavyOuterBase,
    onBackground = TextOnNavy,
    surface = NavyCard,
    onSurface = TextOnNavy,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = TextSlateMuted,
    outline = NavyBorder
)

private val BlackM3Colors = darkColorScheme(
    primary = GlowCyan,
    onPrimary = BlackOuterBase,
    primaryContainer = BlackElevated,
    onPrimaryContainer = CyanSoft,
    secondary = CyanSoft,
    onSecondary = BlackOuterBase,
    secondaryContainer = BlackCard,
    onSecondaryContainer = TextOnNavy,
    background = BlackOuterBase,
    onBackground = TextOnNavy,
    surface = BlackCard,
    onSurface = TextOnNavy,
    surfaceVariant = BlackElevated,
    onSurfaceVariant = TextSlateMuted,
    outline = BlackBorder
)

private val DarkTealM3Colors = darkColorScheme(
    primary = TealGlowAccent,
    onPrimary = TealOuterBase,
    primaryContainer = TealElevated,
    onPrimaryContainer = TealGlowSoft,
    secondary = TealGlowSoft,
    onSecondary = TealOuterBase,
    secondaryContainer = TealCard,
    onSecondaryContainer = TextOnTeal,
    background = TealOuterBase,
    onBackground = TextOnTeal,
    surface = TealCard,
    onSurface = TextOnTeal,
    surfaceVariant = TealElevated,
    onSurfaceVariant = TextTealMuted,
    outline = TealBorder
)

private val DarkPurpleM3Colors = darkColorScheme(
    primary = PurpleGlowAccent,
    onPrimary = PurpleOuterBase,
    primaryContainer = PurpleElevated,
    onPrimaryContainer = PurpleGlowSoft,
    secondary = PurpleGlowSoft,
    onSecondary = PurpleOuterBase,
    secondaryContainer = PurpleCard,
    onSecondaryContainer = TextOnPurple,
    background = PurpleOuterBase,
    onBackground = TextOnPurple,
    surface = PurpleCard,
    onSurface = TextOnPurple,
    surfaceVariant = PurpleElevated,
    onSurfaceVariant = TextPurpleMuted,
    outline = PurpleBorder
)

val AwqatShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(28.dp)
)

fun resolveAwqatThemeColors(
    themePreference: ThemePreference,
    systemDark: Boolean
): Pair<androidx.compose.material3.ColorScheme, AwqatColors> = when (themePreference) {
    ThemePreference.DARK -> DeepNavyM3Colors to DeepNavyAwqatColors
    ThemePreference.BLACK -> BlackM3Colors to BlackAwqatColors
    ThemePreference.DARK_TEAL -> DarkTealM3Colors to DarkTealAwqatColors
    ThemePreference.DARK_PURPLE -> DarkPurpleM3Colors to DarkPurpleAwqatColors
    ThemePreference.LIGHT -> LightM3Colors to LightAwqatColors
    ThemePreference.SYSTEM -> if (systemDark) {
        BlackM3Colors to BlackAwqatColors
    } else {
        LightM3Colors to LightAwqatColors
    }
}

@Composable
fun AwqatTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val (m3Colors, awqatColors) = resolveAwqatThemeColors(themePreference, systemDark)

    CompositionLocalProvider(LocalAwqatColors provides awqatColors) {
        MaterialTheme(
            colorScheme = m3Colors,
            typography = NoorTypography,
            shapes = AwqatShapes,
            content = content
        )
    }
}
