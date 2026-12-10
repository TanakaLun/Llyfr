package io.github.tanakalun.llyfr.ui.components

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.*
import io.github.tanakalun.llyfr.ui.AppTheme
import io.github.tanakalun.llyfr.ui.LocalUiStyle
import io.github.tanakalun.llyfr.ui.UiStyle





@Composable
fun Scaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {}, bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {}, floatingToolbar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    containerColor: Color = AppTheme.colorScheme.pageBackground,
    contentWindowInsets: WindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
    content: @Composable (PaddingValues) -> Unit,
) {
    val latest by rememberUpdatedState(content)
    val body = remember { movableContentOf<PaddingValues> { padding -> latest(padding) } }
    val latesttopBar by rememberUpdatedState(topBar)
    val stabletopBar = remember { movableContentOf { latesttopBar() } }
    val latestbottomBar by rememberUpdatedState(bottomBar)
    val stablebottomBar = remember { movableContentOf { latestbottomBar() } }
    val latestfloatingActionButton by rememberUpdatedState(floatingActionButton)
    val stablefloatingActionButton = remember { movableContentOf { latestfloatingActionButton() } }
    val latestfloatingToolbar by rememberUpdatedState(floatingToolbar)
    val stablefloatingToolbar = remember { movableContentOf { latestfloatingToolbar() } }
    val latestsnackbarHost by rememberUpdatedState(snackbarHost)
    val stablesnackbarHost = remember { movableContentOf { latestsnackbarHost() } }
    if (isCoui()) {
        io.github.tanakalun.llyfr.ui.components.coui.CouiScaffold(
            modifier, stabletopBar, stablebottomBar, stablefloatingActionButton, stablefloatingToolbar,
            stablesnackbarHost, containerColor, contentWindowInsets,
        ) { body(it) }
    } else {
        top.yukonga.miuix.kmp.basic.Scaffold(modifier = modifier, topBar = stabletopBar,
            bottomBar = stablebottomBar, floatingActionButton = stablefloatingActionButton,
            floatingToolbar = stablefloatingToolbar, snackbarHost = stablesnackbarHost,
            containerColor = containerColor, contentWindowInsets = contentWindowInsets,
        ) { body(it) }
    }
}

class ScrollBehavior internal constructor(
    internal val miuix: top.yukonga.miuix.kmp.basic.ScrollBehavior,
    internal val coui: io.github.suqi8.coui.kmp.basic.ScrollBehavior,
    private val useCoui: Boolean,
) {
    val contentOffset get() = if (useCoui) coui.state.contentOffset else miuix.state.contentOffset
    val overscrollOffset get() = if (useCoui) 0f else miuix.state.overscrollOffset
    val nestedScrollConnection get() = if (useCoui) coui.nestedScrollConnection else miuix.nestedScrollConnection
}
@Composable
fun AppScrollBehavior(): ScrollBehavior {
    val m = top.yukonga.miuix.kmp.basic.MiuixScrollBehavior()
    val c = io.github.suqi8.coui.kmp.basic.COUIScrollBehavior()
    val useCoui = isCoui()
    return remember(m, c, useCoui) { ScrollBehavior(m, c, useCoui) }
}
