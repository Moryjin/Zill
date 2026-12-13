package com.app.sirajmessenger

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.app.sirajmessenger.data.media.SirajMediaEngine
import com.app.sirajmessenger.data.model.AppThemeMode
import com.app.sirajmessenger.data.model.SirajAccentPreset
import com.app.sirajmessenger.ui.theme.ArabicSirajStrings
import com.app.sirajmessenger.ui.theme.EnglishSirajStrings
import com.app.sirajmessenger.ui.theme.SirajDarkPalette
import com.app.sirajmessenger.ui.theme.SirajLightPalette
import com.app.sirajmessenger.ui.theme.SirajVaultDarkPalette
import com.app.sirajmessenger.ui.theme.SirajVaultLightPalette
import com.app.sirajmessenger.ui.theme.normalizedForZill
import com.app.sirajmessenger.ui.theme.withAccent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ZillThemeAndBrandTest {

    @Test
    fun legacyLiquidGlassModesMigrateExplicitlyToMatteModes() {
        assertEquals(AppThemeMode.DARK, AppThemeMode.LIQUID_GLASS_DARK.normalizedForZill())
        assertEquals(AppThemeMode.LIGHT, AppThemeMode.LIQUID_GLASS_LIGHT.normalizedForZill())
        assertEquals(AppThemeMode.DARK, AppThemeMode.DARK.normalizedForZill())
        assertEquals(AppThemeMode.LIGHT, AppThemeMode.LIGHT.normalizedForZill())
        assertEquals(AppThemeMode.AMOLED, AppThemeMode.AMOLED.normalizedForZill())
    }

    @Test
    fun accentPresetsHonorTheirTrueHueAndNeverCollideWithVaultAmethyst() {
        val vaultDarkPrimary = SirajVaultDarkPalette.primary
        val vaultLightPrimary = SirajVaultLightPalette.primary
        SirajAccentPreset.entries.forEach { preset ->
            val dark = SirajDarkPalette.withAccent(preset)
            val light = SirajLightPalette.withAccent(preset)
            assertNotEquals("General accent $preset must not match dark Vault Amethyst", vaultDarkPrimary, dark.accent)
            assertNotEquals("General accent $preset must not match light Vault Amethyst", vaultLightPrimary, light.accent)
        }
        // Cobalt must remain blue, never purple
        val cobaltDark = SirajDarkPalette.withAccent(SirajAccentPreset.COBALT)
        assertEquals(Color(0xFF3B82F6), cobaltDark.accent)
        // Amber must remain warm amber
        val amberDark = SirajDarkPalette.withAccent(SirajAccentPreset.AMBER)
        assertEquals(Color(0xFFF59E0B), amberDark.accent)
    }

    @Test
    fun inputBordersExceedCardHairlineOpacityForAccessibility() {
        assertTrue(SirajDarkPalette.inputBorder.alpha >= 0.13f)
        assertTrue(SirajDarkPalette.inputBorder.alpha > SirajDarkPalette.border.alpha)
        assertTrue(SirajLightPalette.inputBorder.alpha >= 0.16f)
        assertTrue(SirajLightPalette.inputBorder.alpha > SirajLightPalette.border.alpha)
    }

    @Test
    fun brandStringsAreZillAndMakeHonestPrivacyClaims() {
        assertEquals("ظل", ArabicSirajStrings.appName)
        assertEquals("Zill", EnglishSirajStrings.appName)
        assertFalse(ArabicSirajStrings.splashTagline.contains("بلا أثر"))
        assertFalse(EnglishSirajStrings.splashTagline.contains("Untraceable", ignoreCase = true))
        assertTrue(EnglishSirajStrings.splashTagline.contains("Private by design"))
    }

    @Test
    fun wcagContrastThresholdsHoldForTextAndInputBorders() {
        fun contrast(a: Color, b: Color): Float {
            val l1 = maxOf(a.luminance(), b.luminance())
            val l2 = minOf(a.luminance(), b.luminance())
            return (l1 + 0.05f) / (l2 + 0.05f)
        }
        // Text >= 4.5:1
        assertTrue(contrast(SirajDarkPalette.text, SirajDarkPalette.background) >= 4.5f)
        assertTrue(contrast(SirajDarkPalette.muted, SirajDarkPalette.surface) >= 4.5f)
        assertTrue(contrast(SirajDarkPalette.myBubbleText, SirajDarkPalette.myBubble) >= 4.5f)
        assertTrue(contrast(SirajDarkPalette.mint, SirajDarkPalette.background) >= 4.5f)
        assertTrue(contrast(SirajLightPalette.text, SirajLightPalette.background) >= 4.5f)
        assertTrue(contrast(SirajLightPalette.muted, SirajLightPalette.surface) >= 4.5f)
        assertTrue(contrast(SirajLightPalette.mint, SirajLightPalette.surface) >= 4.5f)
        // Non-text UI input borders >= 3.0:1
        assertTrue(contrast(SirajDarkPalette.inputBorder, SirajDarkPalette.surface) >= 3.0f)
        assertTrue(contrast(SirajLightPalette.inputBorder, SirajLightPalette.surface) >= 3.0f)
    }

    @Test
    fun voicePlaybackSpeedCyclesCleanly() {
        assertEquals(1.5f, SirajMediaEngine.nextPlaybackSpeed(1.0f), 0.001f)
        assertEquals(2.0f, SirajMediaEngine.nextPlaybackSpeed(1.5f), 0.001f)
        assertEquals(1.0f, SirajMediaEngine.nextPlaybackSpeed(2.0f), 0.001f)
    }
}
