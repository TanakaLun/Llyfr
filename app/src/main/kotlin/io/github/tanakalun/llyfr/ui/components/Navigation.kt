package io.github.tanakalun.llyfr.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem
import top.yukonga.miuix.kmp.basic.NavigationRailValue
import top.yukonga.miuix.kmp.basic.rememberNavigationRailState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import io.github.suqi8.coui.kmp.basic.NavigationBarItem

/** Navigation metadata shared by the two renderers. */
data class NavigationItem(val label: String, val icon: ImageVector)

@Composable
internal fun CouiNavigationBar(items: List<NavigationItem>, selectedIndex: Int, onSelect: (Int) -> Unit,
    floating: Boolean, position: Int, modifier: Modifier = Modifier) {
    if (floating) io.github.suqi8.coui.kmp.basic.FloatingNavigationBar(
        modifier = modifier, horizontalAlignment = when(position) {
            1 -> Alignment.Start; 2 -> Alignment.End; else -> Alignment.CenterHorizontally
        },
    ) {
        items.forEachIndexed { index, item ->
            io.github.suqi8.coui.kmp.basic.FloatingNavigationBarItem(
                selected = selectedIndex == index, onClick = { onSelect(index) }, icon = item.icon, label = item.label,
            )
        }
    } else io.github.suqi8.coui.kmp.basic.NavigationBar(modifier = modifier) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(selected = selectedIndex == index, onClick = { onSelect(index) }, icon = item.icon, label = item.label)
        }
    }
}

@Composable
internal fun CouiNavigationRail(items: List<NavigationItem>, selectedIndex: Int, onSelect: (Int) -> Unit,
    expand: Boolean, modifier: Modifier = Modifier) {
    io.github.suqi8.coui.kmp.basic.NavigationRail(modifier = modifier,
        mode = if (expand) io.github.suqi8.coui.kmp.basic.NavigationRailDisplayMode.IconAndText
            else io.github.suqi8.coui.kmp.basic.NavigationRailDisplayMode.IconOnly,
    ) {
        items.forEachIndexed { index, item ->
            io.github.suqi8.coui.kmp.basic.NavigationRailItem(
                selected = selectedIndex == index, onClick = { onSelect(index) }, icon = item.icon, label = item.label,
            )
        }
    }
}

@Composable
fun AppNavigationRail(items: List<NavigationItem>, selectedIndex: Int, onSelect: (Int) -> Unit,
    expandRail: Boolean, backdrop: AppBackdrop?, modifier: Modifier = Modifier) {
    if (isGlassEffectActive()) {
        GlassNavigationRailHost(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            backdrop = backdrop,
            expandRail = expandRail,
            modifier = modifier,
        )
        return
    }
    if (io.github.tanakalun.llyfr.ui.LocalUiStyle.current == io.github.tanakalun.llyfr.ui.UiStyle.Coui) {
        io.github.tanakalun.llyfr.ui.components.CouiNavigationRail(
            items = items, selectedIndex = selectedIndex,
            expand = expandRail, modifier = modifier,
            onSelect = onSelect,
        )
        return
    }
    val railState = rememberNavigationRailState(
        initialValue = if (expandRail) NavigationRailValue.Expanded else NavigationRailValue.Collapsed,
    )
    LaunchedEffect(expandRail) {
        if (expandRail) railState.expand() else railState.collapse()
    }
    NavigationRail(
        state = railState,
        modifier = modifier,
    ) {
        items.forEachIndexed { index, item ->
            NavigationRailItem(
                selected = selectedIndex == index,
                onClick = { onSelect(index) },
                icon = item.icon,
                label = item.label,
            )
        }
    }
}

@Composable
fun AppMainNavigationBar(items: List<NavigationItem>, selectedIndex: Int, onSelect: (Int) -> Unit,
    backdrop: AppBackdrop?, modifier: Modifier = Modifier) {
    val settings = io.github.tanakalun.llyfr.data.settings.SettingsStore
    androidx.compose.foundation.layout.Box(modifier) {
        when {
            isCoui() -> CouiNavigationBar(items, selectedIndex, onSelect, settings.useFloatingNavbar, settings.floatingNavbarPosition)
            isGlassEffectActive() -> AppNavigationBar(items, selectedIndex, onSelect, backdrop,
                Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            else -> io.github.tanakalun.llyfr.ui.components.miuix.MiuixNavigationBar(items,
                selectedIndex, onSelect, backdrop, isBlurEffectActive() && backdrop != null,
                if (isBlurEffectActive() && backdrop != null) androidx.compose.ui.graphics.Color.Transparent else io.github.tanakalun.llyfr.ui.AppTheme.colorScheme.surface,
                settings.useFloatingNavbar, settings.floatingNavbarPosition)
        }
    }
}

val GlassRailContentInset get() = top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults.Margin + top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults.ExpandedWidth
