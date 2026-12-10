package io.github.tanakalun.llyfr.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import io.github.tanakalun.llyfr.ui.components.AppIconButton
import io.github.tanakalun.llyfr.ui.components.isGlassEffectActive
import io.github.tanakalun.llyfr.ui.components.Icon
import io.github.tanakalun.llyfr.ui.components.IconButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.ChevronBackward
import top.yukonga.miuix.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.tanakalun.llyfr.ui.LocalUiStyle
import io.github.tanakalun.llyfr.ui.UiStyle
import io.github.tanakalun.llyfr.ui.AppTheme

@Composable
fun BackNavigationIcon(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = AppTheme.colorScheme.onBackground,
) {
    if (isGlassEffectActive()) {
        AppIconButton(
            icon = MiuixIcons.Glass.ChevronBackward,
            contentDescription = null,
            onClick = onClick,
            modifier = modifier,
            tint = AppTheme.colorScheme.onSurface,
        )
        return
    }
    val layoutDirection = LocalLayoutDirection.current
    IconButton(
        modifier = modifier,
        onClick = onClick,
    ) {
        Icon(
            modifier = Modifier.graphicsLayer {
                if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
            },
            imageVector = if (LocalUiStyle.current == UiStyle.Coui) COUIIcons.Back else MiuixIcons.Back,
            contentDescription = null,
            tint = tint,
        )
    }
}
