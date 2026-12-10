package io.github.tanakalun.llyfr.ui

import androidx.compose.runtime.staticCompositionLocalOf

/** Stable ids are shared by preferences and backups; declaration order is not storage. */
enum class UiStyle(val id: String) {
    Miuix("miuix"), Coui("coui");
    companion object {
        fun parse(id: String?): UiStyle = entries.firstOrNull { it.id == id } ?: Miuix
    }
}
val LocalUiStyle = staticCompositionLocalOf { UiStyle.Miuix }
