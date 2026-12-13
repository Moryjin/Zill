package com.app.sirajmessenger.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.sirajmessenger.core.ui.R
import com.app.sirajmessenger.data.model.AppThemeMode
import com.app.sirajmessenger.data.model.SirajAccentPreset

val ReadexProFamily = FontFamily(
    Font(R.font.readex_pro_semibold, FontWeight.SemiBold),
    Font(R.font.readex_pro_bold, FontWeight.Bold),
)

val IbmPlexArabicFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

@Immutable
data class SirajSpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
)

@Immutable
data class SirajRadii(
    val chip: Dp = 12.dp,
    val input: Dp = 14.dp,
    val button: Dp = 14.dp,
    val card: Dp = 18.dp,
    val bubble: Dp = 20.dp,
    val sheet: Dp = 24.dp,
)

@Immutable
data class SirajPalette(
    val isDark: Boolean,
    val isLiquidGlass: Boolean = false,
    val background: Color,
    val surface: Color,
    val elevated: Color,
    val border: Color,
    val inputBorder: Color = border,
    val inputBorderFocused: Color = Color(0xBF2DD4BF),
    val glassRimTop: Color = Color.Transparent,
    val glassRimBottom: Color = Color.Transparent,
    val ambientOrbPrimary: Color = Color.Transparent,
    val ambientOrbSecondary: Color = Color.Transparent,
    val text: Color,
    val muted: Color,
    val primary: Color,
    val primaryInk: Color,
    val primarySoft: Color,
    val accent: Color = Color(0xFF2DD4BF),
    val accentSoft: Color = Color(0x1F2DD4BF),
    val mint: Color,
    val mintSoft: Color,
    val vaultAccent: Color = Color(0xFF8B5CF6),
    val vaultAccentSoft: Color = Color(0x248B5CF6),
    val danger: Color,
    val dangerSoft: Color,
    val nightCard: Color,
    val nightText: Color,
    val nightMuted: Color,
    val myBubble: Color,
    val myBubbleText: Color,
    val myBubbleBorder: Color = Color.Transparent,
    val theirBubble: Color,
)

/**
 * Explicit migration from retired Liquid Glass theme modes into Matte Stealth modes.
 */
fun AppThemeMode.normalizedForZill(): AppThemeMode = when (this) {
    AppThemeMode.LIQUID_GLASS_DARK -> AppThemeMode.DARK
    AppThemeMode.LIQUID_GLASS_LIGHT -> AppThemeMode.LIGHT
    AppThemeMode.DARK -> AppThemeMode.DARK
    AppThemeMode.LIGHT -> AppThemeMode.LIGHT
    AppThemeMode.AMOLED -> AppThemeMode.AMOLED
}

/** Zill Daylight Mist — crisp matte light surfaces with high-contrast slate ink. */
val SirajLightPalette = SirajPalette(
    isDark = false,
    isLiquidGlass = false,
    background = Color(0xFFF6F7F9),
    surface = Color(0xFFFFFFFF),
    elevated = Color(0xFFECEFF4),
    border = Color(0x140F172A),           // 8% hairline for cards
    inputBorder = Color(0x2E0F172A),      // 18% WCAG-legible input border
    inputBorderFocused = Color(0xFF0D9488),
    text = Color(0xFF0F172A),
    muted = Color(0xFF475569),
    primary = Color(0xFF0F172A),
    primaryInk = Color(0xFFF8FAFC),
    primarySoft = Color(0x140F172A),
    accent = Color(0xFF0D9488),
    accentSoft = Color(0x1A0D9488),
    mint = Color(0xFF0D9488),
    mintSoft = Color(0x1A0D9488),
    vaultAccent = Color(0xFF7C3AED),
    vaultAccentSoft = Color(0x1A7C3AED),
    danger = Color(0xFFE11D48),
    dangerSoft = Color(0x1AE11D48),
    nightCard = Color(0xFF10141C),
    nightText = Color(0xFFF3F4F6),
    nightMuted = Color(0xFF94A3B8),
    myBubble = Color(0xFF0F172A),
    myBubbleText = Color(0xFFF8FAFC),
    myBubbleBorder = Color(0x2E0D9488),
    theirBubble = Color(0xFFFFFFFF),
)

/** Zill Matte Stealth Dark — obsidian canvas, hairline borders, Crisp Platinum & Spectral Teal. */
val SirajDarkPalette = SirajPalette(
    isDark = true,
    isLiquidGlass = false,
    background = Color(0xFF080A0E),
    surface = Color(0xFF10141C),
    elevated = Color(0xFF171D28),
    border = Color(0x12FFFFFF),           // 7% hairline for cards
    inputBorder = Color(0x24FFFFFF),      // 14% WCAG-legible input border
    inputBorderFocused = Color(0xBF2DD4BF),
    text = Color(0xFFF3F4F6),
    muted = Color(0xFF94A3B8),
    primary = Color(0xFFE2E8F0),          // Crisp Platinum
    primaryInk = Color(0xFF080A0E),
    primarySoft = Color(0x1AE2E8F0),
    accent = Color(0xFF2DD4BF),           // Spectral Teal
    accentSoft = Color(0x1F2DD4BF),
    mint = Color(0xFF2DD4BF),
    mintSoft = Color(0x1F2DD4BF),
    vaultAccent = Color(0xFF8B5CF6),      // Night Amethyst (exclusive to Vault)
    vaultAccentSoft = Color(0x248B5CF6),
    danger = Color(0xFFF43F5E),
    dangerSoft = Color(0x20F43F5E),
    nightCard = Color(0xFF0D1119),
    nightText = Color(0xFFF3F4F6),
    nightMuted = Color(0xFF94A3B8),
    myBubble = Color(0xFF202C3D),         // Distinct separation vs #10141C surface at low brightness
    myBubbleText = Color(0xFFF3F4F6),
    myBubbleBorder = Color(0x422DD4BF),   // 26% Spectral Teal rim
    theirBubble = Color(0xFF10141C),
)

/** Zill Pure Black AMOLED — zero-pixel background with calibrated elevated surfaces. */
val SirajAmoledPalette = SirajDarkPalette.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF0B0E14),
    elevated = Color(0xFF131822),
    border = Color(0x17FFFFFF),
    inputBorder = Color(0x29FFFFFF),
    nightCard = Color(0xFF080A0F),
    myBubble = Color(0xFF1C2736),
    theirBubble = Color(0xFF0D1119),
)

/** Retired aliases kept only for source compatibility; always map to Matte Stealth palettes. */
val SirajLiquidGlassDarkPalette = SirajDarkPalette
val SirajLiquidGlassLightPalette = SirajLightPalette

/** Exclusive Night Amethyst Vault palettes — never exposed as a general customization accent. */
val SirajVaultDarkPalette = SirajDarkPalette.copy(
    background = Color(0xFF07060F),
    surface = Color(0xFF110E1F),
    elevated = Color(0xFF1B1530),
    border = Color(0x388B5CF6),
    inputBorder = Color(0x618B5CF6),
    inputBorderFocused = Color(0xD9A78BFA),
    ambientOrbPrimary = Color(0x1C8B5CF6),
    text = Color(0xFFF5F3FF),
    muted = Color(0xFFA79AC8),
    primary = Color(0xFF8B5CF6),
    primaryInk = Color(0xFFFFFFFF),
    primarySoft = Color(0x268B5CF6),
    accent = Color(0xFFA78BFA),
    accentSoft = Color(0x268B5CF6),
    nightCard = Color(0xFF130F24),
    nightText = Color(0xFFF5F3FF),
    nightMuted = Color(0xFFA79AC8),
    myBubble = Color(0xFF251B47),
    myBubbleText = Color(0xFFF5F3FF),
    myBubbleBorder = Color(0x618B5CF6),
    theirBubble = Color(0xFF141026),
)

val SirajVaultLightPalette = SirajLightPalette.copy(
    background = Color(0xFFF6F5FC),
    surface = Color(0xFFFFFFFF),
    elevated = Color(0xFFEFEBFD),
    border = Color(0x2E7C3AED),
    inputBorder = Color(0x527C3AED),
    inputBorderFocused = Color(0xFF7C3AED),
    ambientOrbPrimary = Color(0x147C3AED),
    primary = Color(0xFF7C3AED),
    primaryInk = Color(0xFFFFFFFF),
    primarySoft = Color(0x1F7C3AED),
    accent = Color(0xFF7C3AED),
    accentSoft = Color(0x1F7C3AED),
    myBubble = Color(0xFF4C1D95),
    myBubbleText = Color(0xFFFFFFFF),
    myBubbleBorder = Color(0x4D7C3AED),
    theirBubble = Color(0xFFFFFFFF),
)

/**
 * Honest accent customization: primary controls stay Crisp Platinum / Deep Graphite while
 * secondary accent highlights and sent-bubble rims honor each preset's true hue.
 * Night Amethyst (#8B5CF6) is intentionally excluded so Private Vault isolation stays unique.
 */
fun SirajPalette.withAccent(accent: SirajAccentPreset): SirajPalette = when (accent) {
    SirajAccentPreset.EMERALD -> if (isDark) {
        copy(
            accent = Color(0xFF2DD4BF),
            accentSoft = Color(0x1F2DD4BF),
            inputBorderFocused = Color(0xBF2DD4BF),
            myBubbleBorder = Color(0x422DD4BF),
        )
    } else {
        copy(
            accent = Color(0xFF0D9488),
            accentSoft = Color(0x1A0D9488),
            inputBorderFocused = Color(0xFF0D9488),
            myBubbleBorder = Color(0x330D9488),
        )
    }

    SirajAccentPreset.AMBER -> if (isDark) {
        copy(
            accent = Color(0xFFF59E0B),
            accentSoft = Color(0x22F59E0B),
            inputBorderFocused = Color(0xBFF59E0B),
            myBubbleBorder = Color(0x42F59E0B),
        )
    } else {
        copy(
            accent = Color(0xFFD97706),
            accentSoft = Color(0x1AD97706),
            inputBorderFocused = Color(0xFFD97706),
            myBubbleBorder = Color(0x33D97706),
        )
    }

    SirajAccentPreset.COBALT -> if (isDark) {
        copy(
            accent = Color(0xFF3B82F6),
            accentSoft = Color(0x243B82F6),
            inputBorderFocused = Color(0xBF3B82F6),
            myBubbleBorder = Color(0x473B82F6),
        )
    } else {
        copy(
            accent = Color(0xFF2563EB),
            accentSoft = Color(0x1A2563EB),
            inputBorderFocused = Color(0xFF2563EB),
            myBubbleBorder = Color(0x382563EB),
        )
    }

    SirajAccentPreset.ROSE -> if (isDark) {
        copy(
            accent = Color(0xFFF43F5E),
            accentSoft = Color(0x22F43F5E),
            inputBorderFocused = Color(0xBFF43F5E),
            myBubbleBorder = Color(0x42F43F5E),
        )
    } else {
        copy(
            accent = Color(0xFFE11D48),
            accentSoft = Color(0x1AE11D48),
            inputBorderFocused = Color(0xFFE11D48),
            myBubbleBorder = Color(0x33E11D48),
        )
    }
}

val LocalSirajPalette = staticCompositionLocalOf { SirajDarkPalette }
val LocalSirajSpacing = staticCompositionLocalOf { SirajSpacing() }
val LocalSirajRadii = staticCompositionLocalOf { SirajRadii() }

val SirajTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = ReadexProFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 27.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = ReadexProFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 29.sp,
        letterSpacing = 0.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = ReadexProFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = ReadexProFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = IbmPlexArabicFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.5.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = IbmPlexArabicFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = IbmPlexArabicFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = IbmPlexArabicFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = IbmPlexArabicFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = IbmPlexArabicFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.sp,
    ),
)

@Composable
fun SirajTheme(
    themeMode: AppThemeMode,
    accentPreset: SirajAccentPreset = SirajAccentPreset.EMERALD,
    isRtl: Boolean = true,
    content: @Composable () -> Unit,
) {
    val normalized = themeMode.normalizedForZill()
    val basePalette = when (normalized) {
        AppThemeMode.LIGHT -> SirajLightPalette
        AppThemeMode.AMOLED -> SirajAmoledPalette
        else -> SirajDarkPalette
    }
    val rawPalette = basePalette.withAccent(accentPreset)
    val animSpec = tween<Color>(durationMillis = 220)
    val animBg by animateColorAsState(rawPalette.background, animSpec, label = "zillBg")
    val animSurface by animateColorAsState(rawPalette.surface, animSpec, label = "zillSurface")
    val animElevated by animateColorAsState(rawPalette.elevated, animSpec, label = "zillElevated")
    val animBorder by animateColorAsState(rawPalette.border, animSpec, label = "zillBorder")
    val animInputBorder by animateColorAsState(rawPalette.inputBorder, animSpec, label = "zillInputBorder")
    val animText by animateColorAsState(rawPalette.text, animSpec, label = "zillText")
    val animMuted by animateColorAsState(rawPalette.muted, animSpec, label = "zillMuted")
    val animPrimary by animateColorAsState(rawPalette.primary, animSpec, label = "zillPrimary")
    val animAccent by animateColorAsState(rawPalette.accent, animSpec, label = "zillAccent")
    val palette = rawPalette.copy(
        background = animBg,
        surface = animSurface,
        elevated = animElevated,
        border = animBorder,
        inputBorder = animInputBorder,
        text = animText,
        muted = animMuted,
        primary = animPrimary,
        accent = animAccent,
    )

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.primaryInk,
            secondary = palette.mint,
            background = palette.background,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.elevated,
            onSurfaceVariant = palette.muted,
            outline = palette.inputBorder,
            error = palette.danger,
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.primaryInk,
            secondary = palette.mint,
            background = palette.background,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.elevated,
            onSurfaceVariant = palette.muted,
            outline = palette.inputBorder,
            error = palette.danger,
        )
    }

    CompositionLocalProvider(
        LocalSirajPalette provides palette,
        LocalSirajSpacing provides SirajSpacing(),
        LocalSirajRadii provides SirajRadii(),
        LocalSirajStrings provides if (isRtl) ArabicSirajStrings else EnglishSirajStrings,
        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SirajTypography,
            content = content,
        )
    }
}

/**
 * Exclusive Night Amethyst atmospheric wrapper for Private Vault screens so vault isolation
 * is immediately perceptible and smoothly animated upon entry/exit.
 */
@Composable
fun SirajVaultAtmosphere(
    active: Boolean = true,
    content: @Composable () -> Unit,
) {
    val current = LocalSirajPalette.current
    val target = if (!active) {
        current
    } else if (current.isDark) {
        SirajVaultDarkPalette
    } else {
        SirajVaultLightPalette
    }
    val spec = tween<Color>(durationMillis = 280)
    val bg by animateColorAsState(target.background, spec, label = "vaultBg")
    val surface by animateColorAsState(target.surface, spec, label = "vaultSurface")
    val elevated by animateColorAsState(target.elevated, spec, label = "vaultElevated")
    val border by animateColorAsState(target.border, spec, label = "vaultBorder")
    val inputBorder by animateColorAsState(target.inputBorder, spec, label = "vaultInputBorder")
    val primary by animateColorAsState(target.primary, spec, label = "vaultPrimary")
    val accent by animateColorAsState(target.accent, spec, label = "vaultAccent")

    val vaultPalette = target.copy(
        background = bg,
        surface = surface,
        elevated = elevated,
        border = border,
        inputBorder = inputBorder,
        primary = primary,
        accent = accent,
    )
    CompositionLocalProvider(LocalSirajPalette provides vaultPalette, content = content)
}
