package io.github.tanakalun.llyfr.ui.components.coui

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.effect.LocalMaterialBackdrop
import io.github.suqi8.coui.kmp.effect.LocalPopupMaterialBlur

@Composable
internal fun CouiScaffold(modifier: Modifier, topBar: @Composable () -> Unit,
    bottomBar: @Composable () -> Unit, floatingActionButton: @Composable () -> Unit,
    floatingToolbar: @Composable () -> Unit, snackbarHost: @Composable () -> Unit,
    containerColor: Color, contentWindowInsets: WindowInsets,
    content: @Composable (PaddingValues) -> Unit,
) {
    val backdrop = rememberPageBackdrop()
    val popup = rememberPopupMaterialBlur(backdrop)
    val material = rememberMaterialBackdropProvider(backdrop)
    CompositionLocalProvider(LocalPageBackdrop provides backdrop, LocalPopupMaterialBlur provides popup) {
        Scaffold(modifier = modifier,
            topBar = { CompositionLocalProvider(LocalMaterialBackdrop provides material) { topBar() } },
            bottomBar = { CompositionLocalProvider(LocalMaterialBackdrop provides material) { bottomBar() } },
            floatingActionButton = { CompositionLocalProvider(LocalMaterialBackdrop provides material) { floatingActionButton() } },
            floatingToolbar = { CompositionLocalProvider(LocalMaterialBackdrop provides material) { floatingToolbar() } },
            snackbarHost = snackbarHost, containerColor = containerColor, contentWindowInsets = contentWindowInsets,
        ) { padding ->
            Box(Modifier.fillMaxSize().then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)) {
                CompositionLocalProvider(LocalMaterialBackdrop provides null) { content(padding) }
            }
        }
    }
}
