package io.github.tanakalun.llyfr.ui.components

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.tanakalun.llyfr.ui.AppTheme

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
    val latestTopBar by rememberUpdatedState(topBar)
    val stableTopBar = remember { movableContentOf { latestTopBar() } }
    val latestBottomBar by rememberUpdatedState(bottomBar)
    val stableBottomBar = remember { movableContentOf { latestBottomBar() } }
    val latestFloatingActionButton by rememberUpdatedState(floatingActionButton)
    val stableFloatingActionButton = remember { movableContentOf { latestFloatingActionButton() } }
    val latestFloatingToolbar by rememberUpdatedState(floatingToolbar)
    val stableFloatingToolbar = remember { movableContentOf { latestFloatingToolbar() } }
    val latestSnackbarHost by rememberUpdatedState(snackbarHost)
    val stableSnackbarHost = remember { movableContentOf { latestSnackbarHost() } }
    if (isCoui()) {
        io.github.tanakalun.llyfr.ui.components.coui.CouiScaffold(
            modifier, stableTopBar, stableBottomBar, stableFloatingActionButton, stableFloatingToolbar,
            stableSnackbarHost, containerColor, contentWindowInsets,
        ) { body(it) }
    } else {
        top.yukonga.miuix.kmp.basic.Scaffold(modifier = modifier, topBar = stableTopBar,
            bottomBar = stableBottomBar, floatingActionButton = stableFloatingActionButton,
            floatingToolbar = stableFloatingToolbar, snackbarHost = stableSnackbarHost,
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
fun rememberAppScrollBehavior(): ScrollBehavior {
    val m = top.yukonga.miuix.kmp.basic.MiuixScrollBehavior()
    val c = io.github.suqi8.coui.kmp.basic.COUIScrollBehavior()
    val useCoui = isCoui()
    return remember(m, c, useCoui) { ScrollBehavior(m, c, useCoui) }
}
