package io.github.tanakalun.llyfr.ui.about

import androidx.compose.runtime.Composable
import androidx.compose.foundation.lazy.rememberLazyListState
import io.github.tanakalun.llyfr.ui.LocalUiStyle
import io.github.tanakalun.llyfr.ui.UiStyle
import io.github.tanakalun.llyfr.ui.components.coui.CouiAboutPage
import io.github.tanakalun.llyfr.ui.components.miuix.MiuixAboutPage

@Composable
fun AboutPage() {
    val scrollState = rememberLazyListState()
    if (LocalUiStyle.current == UiStyle.Coui) CouiAboutPage(scrollState = scrollState)
    else MiuixAboutPage(scrollState = scrollState)
}
