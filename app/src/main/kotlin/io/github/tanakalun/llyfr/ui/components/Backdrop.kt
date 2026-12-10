package io.github.tanakalun.llyfr.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.blur.layerBackdrop as miuixLayerBackdrop

/** Opaque sampling handle. Business pages never depend on a library's recording resource. */
class AppBackdrop internal constructor(internal val miuix: top.yukonga.miuix.kmp.blur.LayerBackdrop)

@Composable
internal fun rememberAppBackdrop(background: Color): AppBackdrop {
    val native = top.yukonga.miuix.kmp.blur.rememberLayerBackdrop {
        drawRect(background)
        drawContent()
    }
    return remember(native) { AppBackdrop(native) }
}

fun Modifier.layerBackdrop(backdrop: AppBackdrop): Modifier = miuixLayerBackdrop(backdrop.miuix)
