package io.github.tanakalun.llyfr

import io.github.tanakalun.llyfr.data.backup.BackupSettings
import io.github.tanakalun.llyfr.data.backup.BackupSettingsWrapper
import io.github.tanakalun.llyfr.ui.UiStyle
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class UiSettingsCompatibilityTest {
    @Test fun stablePreferenceIdsAndUnknownFallback() {
        assertEquals(UiStyle.Miuix, UiStyle.parse(null))
        assertEquals(UiStyle.Miuix, UiStyle.parse("future-style"))
        assertEquals(UiStyle.Coui, UiStyle.parse("coui"))
        assertEquals(UiStyle.Miuix, UiStyle.parse("miuix"))
        assertEquals(UiStyle.Miuix, UiStyle.parse("1"))
    }

    @Test fun legacyBackupKeepsMiuixAndMaterialPreferences() {
        val settings = Json.decodeFromString<BackupSettingsWrapper>(
            """{"settings":{"colorMode":2,"materialEffect":2,"blurStyle":1}}"""
        ).settings
        assertEquals("miuix", settings.uiStyle)
        assertTrue(settings.couiMaterialBlur)
        assertEquals(2, settings.materialEffect)
        assertEquals(1, settings.blurStyle)
        assertEquals(2, settings.colorMode)
    }

    @Test fun roundTripPreservesIndependentMaterialSettings() {
        val original = BackupSettings(uiStyle = "coui", couiMaterialBlur = false,
            materialEffect = 2, blurStyle = 1)
        val decoded = Json.decodeFromString<BackupSettings>(Json.encodeToString(original))
        assertEquals(original, decoded)
        assertEquals("miuix", decoded.copy(uiStyle = UiStyle.Miuix.id).uiStyle)
        assertEquals(2, decoded.materialEffect)
        assertFalse(decoded.couiMaterialBlur)
    }
}
