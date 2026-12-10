package io.github.tanakalun.llyfr.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

val LocalDarkMode = compositionLocalOf { 0 }

val KeyColors: List<Pair<String, Color>> = listOf(
    "Default" to Color.Unspecified,
    "Blue" to Color(0xFF3482FF),
    "Green" to Color(0xFF36D167),
    "Purple" to Color(0xFF7C4DFF),
    "Yellow" to Color(0xFFFFB21D),
    "Orange" to Color(0xFFFF5722),
    "Pink" to Color(0xFFE91E63),
    "Teal" to Color(0xFF00BCD4),
)

@Composable
fun AppTheme(
    uiStyle: UiStyle = UiStyle.Miuix,
    colorMode: Int = 0,
    keyColorIndex: Int = 0,
    paletteStyle: Int = 0,
    colorSpec: Int = 0,
    content: @Composable () -> Unit,
) {
    val keyColor = KeyColors.getOrNull(keyColorIndex)?.second?.takeIf { it != Color.Unspecified }
    val spec = ThemeColorSpec.entries.getOrNull(colorSpec) ?: ThemeColorSpec.Spec2021
    val style = ThemePaletteStyle.entries.getOrNull(paletteStyle) ?: ThemePaletteStyle.Content

    val controller = remember(colorMode, keyColor, spec, style) {
        when (colorMode) {
            1 -> ThemeController(ColorSchemeMode.Light)
            2 -> ThemeController(ColorSchemeMode.Dark)
            3 -> ThemeController(ColorSchemeMode.MonetSystem, keyColor = keyColor, colorSpec = spec, paletteStyle = style)
            4 -> ThemeController(ColorSchemeMode.MonetLight, keyColor = keyColor, colorSpec = spec, paletteStyle = style)
            5 -> ThemeController(ColorSchemeMode.MonetDark, keyColor = keyColor, colorSpec = spec, paletteStyle = style)
            else -> ThemeController(ColorSchemeMode.System)
        }
    }

    val couiController = remember(colorMode, keyColor, spec, style) {
        io.github.suqi8.coui.kmp.theme.ThemeController(
            colorSchemeMode = io.github.suqi8.coui.kmp.theme.ColorSchemeMode.entries.firstOrNull {
                it.name == controllerModeName(colorMode)
            } ?: io.github.suqi8.coui.kmp.theme.ColorSchemeMode.System,
            keyColor = keyColor,
            colorSpec = io.github.suqi8.coui.kmp.theme.ThemeColorSpec.entries.firstOrNull { it.name == spec.name } ?: io.github.suqi8.coui.kmp.theme.ThemeColorSpec.Spec2021,
            paletteStyle = io.github.suqi8.coui.kmp.theme.ThemePaletteStyle.entries.firstOrNull { it.name == style.name } ?: io.github.suqi8.coui.kmp.theme.ThemePaletteStyle.Content,
        )
    }
    // Both theme hosts stay in composition. Style changes only replace values and leaf widgets.
    CompositionLocalProvider(LocalDarkMode provides colorMode, LocalUiStyle provides uiStyle) {
        MiuixTheme(controller = controller) {
            io.github.suqi8.coui.kmp.theme.COUITheme(controller = couiController) {
                val colors = AppTheme.colorScheme
                val selection = androidx.compose.foundation.text.selection.TextSelectionColors(
                    colors.primary, colors.primary.copy(alpha = 0.3f),
                )
                val indication = if (uiStyle == UiStyle.Coui) io.github.suqi8.coui.kmp.utils.COUIIndication()
                    else top.yukonga.miuix.kmp.utils.MiuixIndication()
                CompositionLocalProvider(
                    androidx.compose.foundation.text.selection.LocalTextSelectionColors provides selection,
                    androidx.compose.foundation.LocalIndication provides indication,
                    top.yukonga.miuix.kmp.theme.LocalContentColor provides colors.onSurface,
                    io.github.suqi8.coui.kmp.theme.LocalContentColor provides colors.onSurface,
                ) { content() }
            }
        }
    }
}

@Composable
fun isInDarkTheme(): Boolean = when (LocalDarkMode.current) {
    1, 4 -> false
    2, 5 -> true
    else -> isSystemInDarkTheme()
}

private fun controllerModeName(mode: Int): String = when (mode) {
    1 -> "Light"; 2 -> "Dark"; 3 -> "MonetSystem"; 4 -> "MonetLight"; 5 -> "MonetDark"; else -> "System"
}

/** Project tokens. Page / card / floating panel remain distinct in both design systems. */
object AppTheme {
    val colorScheme: AppColors
        @Composable get() {
            val m = MiuixTheme.colorScheme
            val c = io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
            return if (LocalUiStyle.current == UiStyle.Coui) AppColors(
                c.backgroundWithCard, c.cardBackground, c.surface, c.labelPrimary,
                c.labelSecondary, c.labelTertiary, c.disabledNeutral, c.primary,
                c.onPrimary, c.containerTheme, c.labelOnColor, c.secondaryContainer,
                c.error, c.errorTextBg, c.onError, c.error, c.outline,
            ) else AppColors(m.surface, m.surfaceContainer, m.background, m.onSurface,
                m.onSurfaceVariantSummary, m.onSurfaceVariantActions, m.disabledOnSurface,
                m.primary, m.onPrimary, m.primaryContainer, m.onPrimaryContainer,
                m.secondaryContainer, m.error, m.error.copy(alpha = 0.12f), m.onError, m.error, m.outline)
        }
    val textStyles: AppTextStyles
        @Composable get() {
            val m = MiuixTheme.textStyles
            val c = io.github.suqi8.coui.kmp.theme.COUITheme.textStyles
            return if (LocalUiStyle.current == UiStyle.Coui) AppTextStyles(c.displayS, c.bodyXL, c.bodyM, c.bodyS, c.buttonL)
                else AppTextStyles(m.title1, m.body1, m.body2, m.footnote1, m.button)
        }
}
data class AppColors(
    val pageBackground: Color, val cardBackground: Color, val panelBackground: Color,
    val primaryText: Color, val secondaryText: Color, val tertiaryText: Color, val disabledText: Color,
    val primary: Color, val onPrimary: Color, val primaryContainer: Color, val onPrimaryContainer: Color,
    val secondaryContainer: Color, val error: Color, val errorContainer: Color,
    val onError: Color, val onErrorContainer: Color, val outline: Color,
) {
    val surface get() = pageBackground
    val surfaceContainer get() = cardBackground
    val onSurface get() = primaryText
    val onBackground get() = primaryText
    val onSurfaceVariantSummary get() = secondaryText
    val onSurfaceVariantActions get() = tertiaryText
}
data class AppTextStyles(val title1: androidx.compose.ui.text.TextStyle,
    val body1: androidx.compose.ui.text.TextStyle, val body2: androidx.compose.ui.text.TextStyle,
    val footnote1: androidx.compose.ui.text.TextStyle, val button: androidx.compose.ui.text.TextStyle)

/** Reads the active native container's content colour, including cards and buttons. */
object LocalContentColor {
    val current: Color
        @Composable get() = if (LocalUiStyle.current == UiStyle.Coui)
            io.github.suqi8.coui.kmp.theme.LocalContentColor.current
        else top.yukonga.miuix.kmp.theme.LocalContentColor.current
}

val PaletteStyleNames = top.yukonga.miuix.kmp.theme.ThemePaletteStyle.entries.map { it.name }
val ColorSpecNames = top.yukonga.miuix.kmp.theme.ThemeColorSpec.entries.map { it.name }
