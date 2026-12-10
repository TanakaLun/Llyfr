package io.github.tanakalun.llyfr

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import io.github.tanakalun.llyfr.data.settings.SettingsStore
import io.github.tanakalun.llyfr.ui.UiStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test

/** Uses the real settings dropdown and checks the shared navigation and preference write path. */
class AppStylePreferenceTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun dropdownSwitchesImmediatelyWithoutReplacingActivity() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        instrumentation.uiAutomation.executeShellCommand(
            "pm grant ${context.packageName} android.permission.POST_NOTIFICATIONS"
        ).close()
        val previousStyle = SettingsStore.uiStyle
        instrumentation.runOnMainSync { SettingsStore.updateUiStyle(UiStyle.Miuix) }
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                var originalActivity: MainActivity? = null
                scenario.onActivity { originalActivity = it }
                val settings = context.getString(R.string.nav_settings)
                val preference = context.getString(R.string.ui_style)
                compose.onAllNodes(hasText(settings) and hasClickAction()).onFirst().performClick()
                compose.onNodeWithText(preference).assertIsDisplayed()
                listOf(UiStyle.Coui, UiStyle.Miuix, UiStyle.Coui).forEach { target ->
                    compose.onNodeWithText(preference).performClick()
                    compose.onNodeWithText(if (target == UiStyle.Coui) "COUI" else "Miuix")
                        .performClick()
                    compose.waitForIdle()
                    compose.onNodeWithText(preference).assertIsDisplayed()
                    compose.runOnIdle {
                        assertEquals(target, SettingsStore.uiStyle)
                        assertEquals(target.id, context.getSharedPreferences("llyfr_settings", Context.MODE_PRIVATE)
                            .getString("uiStyle", null))
                    }
                    scenario.onActivity { assertSame(originalActivity, it) }
                    // A second popup immediately opens: the previous overlay/host was released.
                }
                // A fresh Activity reads the same observable choice and returns to the main screen.
                scenario.recreate()
                compose.waitForIdle()
                compose.runOnIdle { assertEquals(UiStyle.Coui, SettingsStore.uiStyle) }
            }
        } finally {
            instrumentation.runOnMainSync { SettingsStore.updateUiStyle(previousStyle) }
        }
    }
}
