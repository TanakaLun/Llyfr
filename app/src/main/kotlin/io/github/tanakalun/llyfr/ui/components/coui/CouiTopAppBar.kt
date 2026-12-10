package io.github.tanakalun.llyfr.ui.components.coui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.suqi8.coui.kmp.basic.*
import io.github.suqi8.coui.kmp.blur.TopAppBarGlow
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.tanakalun.llyfr.ui.components.AppSearchState
import io.github.tanakalun.llyfr.ui.components.ScrollBehavior

@Composable
internal fun CouiTopAppBar(title: String, modifier: Modifier, large: Boolean, behavior: ScrollBehavior?,
    windowInsets: Boolean, navigationIcon: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit, bottomContent: @Composable () -> Unit,
    search: AppSearchState?, color: Color = Color.Unspecified,
) {
    val backdrop = LocalPageBackdrop.current
    val colors = COUITheme.colorScheme
    val glow: (@Composable BoxScope.() -> Unit)? = if (backdrop != null && color == Color.Unspecified) {
        { TopAppBarGlow(backdrop, behavior?.coui?.glowScrollOffsetPx() ?: 0f,
            colors.isDark, colors.backgroundWithCard, enabled = true) }
    } else null
    val background = if (color != Color.Unspecified) color else if (glow != null) Color.Transparent else colors.backgroundWithCard
    if (large) TopAppBar(title = title, modifier = modifier, color = background,
        scrollBehavior = behavior?.coui, defaultWindowInsetsPadding = windowInsets,
        glow = glow, navigationIcon = navigationIcon, actions = actions,
        searchState = search?.coui, bottomContent = bottomContent)
    else SmallTopAppBar(title = title, modifier = modifier, color = background,
        scrollBehavior = behavior?.coui, defaultWindowInsetsPadding = windowInsets,
        glow = glow, navigationIcon = navigationIcon, actions = actions, bottomContent = bottomContent)
}
