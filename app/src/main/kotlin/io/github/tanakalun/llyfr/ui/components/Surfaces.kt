package io.github.tanakalun.llyfr.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import io.github.tanakalun.llyfr.ui.components.isCoui
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.tanakalun.llyfr.core.PowerSaveModeTracker
import io.github.tanakalun.llyfr.data.settings.SettingsStore
import io.github.tanakalun.llyfr.ui.isInDarkTheme
import io.github.tanakalun.llyfr.ui.components.miuix.BlurredBar
import io.github.tanakalun.llyfr.ui.components.CardColors
import io.github.tanakalun.llyfr.ui.components.CardDefaults
import io.github.tanakalun.llyfr.ui.components.Icon
import io.github.tanakalun.llyfr.ui.components.IconButton
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import io.github.tanakalun.llyfr.ui.components.NavigationItem
import io.github.tanakalun.llyfr.ui.components.ScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TopAppBar
import io.github.tanakalun.llyfr.ui.components.Text
import io.github.tanakalun.llyfr.ui.components.TextButton
import io.github.tanakalun.llyfr.ui.components.TextButtonColors
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import io.github.tanakalun.llyfr.ui.AppTheme

/**
 * 页面级采样层：包裹整个 Scaffold（含正文与顶底栏），供 GlassDialog / GlassBottomSheet /
 * GlassDropdownPreference 等浮层采样。浮层自身渲染在 Scaffold 的 popup host（独立 window），
 * 因此不会发生自采样。
 */
val LocalPageBackdrop = compositionLocalOf<AppBackdrop?> { null }

/** 开屏语境下是否启用 glass 材质（省电 / 不支持运行时着色器时自动降级）。 */
@Composable
fun isGlassEffectActive(): Boolean {
    val powerSave by PowerSaveModeTracker.isPowerSaveMode.collectAsState()
    return !isCoui() && SettingsStore.materialEffect == SettingsStore.EFFECT_GLASS &&
        !powerSave &&
        isRuntimeShaderSupported()
}

/** 开屏语境下是否启用 miuix blur（省电时自动降级）。 */
@Composable
fun isBlurEffectActive(): Boolean {
    val powerSave by PowerSaveModeTracker.isPowerSaveMode.collectAsState()
    return !isCoui() && SettingsStore.materialEffect == SettingsStore.EFFECT_BLUR && !powerSave
}

/**
 * 记录当前内容的采样层；关闭质感或省电/不支持时返回 null（组件自动回退不透明底色）。
 * 录制前先铺一层不透明 surface，避免透明区域采样出黑底。
 */
@Composable
fun rememberSurfaceBackdrop(): AppBackdrop? {
    val effect = SettingsStore.materialEffect
    val powerSave by PowerSaveModeTracker.isPowerSaveMode.collectAsState()
    if (isCoui() || effect == SettingsStore.EFFECT_NONE || powerSave || !isRuntimeShaderSupported()) return null
    val surfaceColor = AppTheme.colorScheme.surface
    return rememberAppBackdrop(surfaceColor)
}

/**
 * 浮层（sheet）内嵌 Card 的配色，复刻 Miuix example：
 * - glass：`onBackground` 低透明度填充（深色 36/255、浅色 15/255），让玻璃材质透出；
 * - 非 glass：`secondaryContainer`，与 sheet 背景区分开（example 的 BottomSheetSection 做法）。
 */
@Composable
fun sheetCardColors(): CardColors {
    return if (isGlassEffectActive()) {
        val alpha = if (isInDarkTheme()) 36f / 255f else 15f / 255f
        CardDefaults.defaultColors(
            color = AppTheme.colorScheme.onBackground.copy(alpha = alpha),
        )
    } else {
        CardDefaults.defaultColors(
            color = AppTheme.colorScheme.secondaryContainer,
        )
    }
}

/**
 * 非折叠顶栏必须把 [ScrollBehavior] 的收缩上限钉到 0。
 * 否则 [MiuixScrollBehavior] 会把滚动手势当作“折叠顶栏”吞掉，列表完全滚不动。
 */
@Composable
fun PinScrollBehaviorToRest(scrollBehavior: ScrollBehavior?) {
    SideEffect {
        scrollBehavior?.coui?.state?.let { state ->
            state.heightOffsetLimit = 0f
            state.heightOffset = 0f
        }
        scrollBehavior?.miuix?.state?.let { state ->
            if (state.heightOffsetLimit != 0f) state.heightOffsetLimit = 0f
            if (state.heightOffset != 0f) state.heightOffset = 0f
        }
    }
}

/** 顶栏：glass 模式用 GlassTopAppBar，miuix blur 沿用 BlurredBar，无质感时用纯色。 */
@Composable
fun AppTopAppBar(
    title: String,
    backdrop: AppBackdrop?,
    modifier: Modifier = Modifier,
    large: Boolean = true,
    scrollBehavior: ScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
    searchState: io.github.tanakalun.llyfr.ui.components.AppSearchState? = null,
    color: Color = Color.Unspecified,
) {
    val surfaceColor = color.takeOrElse { AppTheme.colorScheme.surface }
    if (!large) PinScrollBehaviorToRest(scrollBehavior)
    when {
        isCoui() -> {
            io.github.tanakalun.llyfr.ui.components.coui.CouiTopAppBar(
                title, modifier, large, scrollBehavior, defaultWindowInsetsPadding,
                navigationIcon, actions, bottomContent, searchState, color,
            )
        }
        isGlassEffectActive() -> {
            if (large) {
                GlassTopAppBar(
                    title = title,
                    modifier = modifier,
                    expandable = true,
                    backdrop = backdrop?.miuix,
                    scrollBehavior = scrollBehavior?.miuix,
                    progressiveBlur = true,
                    style = GlassDefaults.style(isInDarkTheme()),
                    defaultWindowInsetsPadding = defaultWindowInsetsPadding,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    bottomContent = bottomContent,
                )
            } else if (scrollBehavior != null) {
                // 紧凑顶栏也要跟着滚动状态进模糊；写死 false 会让 band 永远不出现。
                GlassTopAppBar(
                    title = title,
                    modifier = modifier,
                    expandable = false,
                    progressiveBlur = true,
                    backdrop = backdrop?.miuix,
                    scrollBehavior = scrollBehavior?.miuix,
                    style = GlassDefaults.style(isInDarkTheme()),
                    defaultWindowInsetsPadding = defaultWindowInsetsPadding,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    bottomContent = bottomContent,
                )
            } else {
                GlassTopAppBar(
                    title = title,
                    isContentScrolled = false,
                    modifier = modifier,
                    expandable = false,
                    progressiveBlur = true,
                    backdrop = backdrop?.miuix,
                    style = GlassDefaults.style(isInDarkTheme()),
                    defaultWindowInsetsPadding = defaultWindowInsetsPadding,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    bottomContent = bottomContent,
                )
            }
        }

        else -> {
            val blurred = isBlurEffectActive() && backdrop != null
            val barColor = if (blurred) Color.Transparent else surfaceColor
            BlurredBar(backdrop = backdrop, blurActive = blurred, scrollBehavior = scrollBehavior) {
                if (large) {
                    TopAppBar(
                        title = title,
                        modifier = modifier,
                        color = barColor,
                        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
                        scrollBehavior = scrollBehavior?.miuix,
                        navigationIcon = navigationIcon,
                        actions = actions,
                        bottomContent = bottomContent,
                    )
                } else {
                    SmallTopAppBar(
                        title = title,
                        modifier = modifier,
                        color = barColor,
                        scrollBehavior = scrollBehavior?.miuix,
                        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
                        navigationIcon = navigationIcon,
                        actions = actions,
                        bottomContent = bottomContent,
                    )
                }
            }
        }
    }
}

/** 图标按钮：glass 模式自动获得 28dp 玻璃按钮与浮动材质。 */
@Composable
fun AppIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: AppBackdrop? = null,
    tint: Color = AppTheme.colorScheme.onSurface,
    enabled: Boolean = true,
) {
    if (isGlassEffectActive() && enabled) {
        GlassIconButton(
            onClick = { if (enabled) onClick() },
            modifier = modifier,
            backdrop = backdrop?.miuix,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(28.dp),
                tint = tint,
            )
        }
    } else {
        IconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
            )
        }
    }
}

/** 文本动作按钮（顶栏里的“完成”等）。 */
@Composable
fun AppTextIconButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = AppTheme.colorScheme.primary,
) {
    if (isGlassEffectActive()) {
        GlassIconButton(onClick = onClick, modifier = modifier) {
            Text(
                text = text,
                style = AppTheme.textStyles.body2,
                color = tint,
            )
        }
    } else {
        IconButton(onClick = onClick, modifier = modifier) {
            Text(
                text = text,
                style = AppTheme.textStyles.body1,
                color = tint,
            )
        }
    }
}

/** 底部导航：glass 模式使用悬浮玻璃胶囊，其余模式保持原有 Miuix NavigationBar 外观。 */
@Composable
fun AppNavigationBar(
    items: List<NavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: AppBackdrop?,
    modifier: Modifier = Modifier,
    defaultWindowInsetsPadding: Boolean = true,
    visible: Boolean = true,
) {
    if (isGlassEffectActive()) {
        GlassNavigationBar(
            items = items.map { GlassNavigationItem(it.icon, it.label) },
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            backdrop = backdrop?.miuix,
            modifier = modifier,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            visible = visible,
            style = GlassDefaults.style(isInDarkTheme()),
        )
    } else {
        NavigationBar(
            modifier = modifier,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        ) {
            items.forEachIndexed { index, item ->
                NavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { onSelect(index) },
                    icon = item.icon,
                    label = item.label,
                )
            }
        }
    }
}

/** 宽屏侧边栏：glass 模式使用悬浮玻璃 rail，并复用同一导航回调。 */
@Composable
fun GlassNavigationRailHost(
    items: List<NavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: AppBackdrop?,
    expandRail: Boolean,
    modifier: Modifier = Modifier,
) {
    val state = rememberGlassNavigationRailState(initialExpanded = expandRail)
    LaunchedEffect(expandRail) { state.expanded = expandRail }
    GlassNavigationRail(
        items = items.map { GlassNavigationItem(it.icon, it.label) },
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        backdrop = backdrop?.miuix,
        modifier = modifier,
        state = state,
        style = GlassDefaults.style(isInDarkTheme()),
    )
}

/** 分段 TabRow：glass 模式使用 example 中的第三款 GlassSegmentedTabRow。 */
@Composable
fun AppSegmentedTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: AppBackdrop?,
    modifier: Modifier = Modifier,
    surfaceAlpha: Float = 1f,
) {
    if (isCoui()) {
        io.github.suqi8.coui.kmp.basic.TabRow(
            tabs = tabs, selectedTabIndex = selectedIndex, onTabSelected = onSelect, modifier = modifier,
        )
    } else if (isGlassEffectActive() && backdrop != null) {
        GlassSegmentedTabRow(
            tabs = tabs,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            backdrop = backdrop.miuix,
            modifier = modifier,
            style = GlassDefaults.style(isInDarkTheme()),
            surfaceAlpha = surfaceAlpha,
        )
    } else {
        TabRow(
            tabs = tabs,
            selectedTabIndex = selectedIndex,
            onTabSelected = onSelect,
            modifier = modifier,
        )
    }
}

/** 下拉偏好：glass 模式使用 GlassDropdownPreference（玻璃 popup），否则回退 Overlay 下拉。 */
@Composable
fun AppDropdownPreference(
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    backdrop: AppBackdrop? = null,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
) {
    val resolvedBackdrop = backdrop ?: LocalPageBackdrop.current
    if (isCoui()) {
        io.github.suqi8.coui.kmp.preference.OverlayDropdownPreference(
            items = items, selectedIndex = selectedIndex, title = title, modifier = modifier,
            summary = summary, enabled = enabled, onSelectedIndexChange = onSelectedIndexChange,
        )
    } else if (isGlassEffectActive()) {
        GlassDropdownPreference(
            onSelectedIndexChange = onSelectedIndexChange,
            items = items,
            selectedIndex = selectedIndex,
            title = title,
            backdrop = resolvedBackdrop?.miuix,
            modifier = modifier,
            enabled = enabled,
            summary = summary,
        )
    } else {
        OverlayDropdownPreference(
            items = items,
            selectedIndex = selectedIndex,
            title = title,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            onSelectedIndexChange = onSelectedIndexChange,
        )
    }
}

enum class AppButtonRole { Normal, Primary, Destructive }

/** 对话框：glass 模式采样页面层，按钮使用 GlassDialogButton。 */
@Composable
fun AppDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    summary: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (isCoui()) {
        val panel = io.github.tanakalun.llyfr.ui.components.coui.panelBlur(io.github.suqi8.coui.kmp.blur.MaterialBlurDefaults::dialog)
        io.github.suqi8.coui.kmp.overlay.OverlayDialog(
            show = show, modifier = modifier, title = title, summary = summary,
            backgroundModifier = panel?.backgroundModifier ?: Modifier,
            backgroundColor = panel?.backgroundColor ?: AppTheme.colorScheme.panelBackground,
            materialStroke = panel != null,
            onDismissRequest = onDismissRequest, content = content,
        )
    } else if (isGlassEffectActive()) {
        GlassDialog(
            show = show,
            backdrop = LocalPageBackdrop.current?.miuix,
            onDismissRequest = onDismissRequest,
            title = title,
            summary = summary,
            modifier = modifier,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                content()
            }
        }
    } else {
        OverlayDialog(
            show = show,
            modifier = modifier,
            title = title,
            summary = summary,
            onDismissRequest = onDismissRequest,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                content()
            }
        }
    }
}

/** 对话框按钮：统一 glass / 普通样式与主次角色。 */
@Composable
fun AppDialogButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    role: AppButtonRole = AppButtonRole.Normal,
) {
    if (isGlassEffectActive()) {
        GlassDialogButton(
            onClick = onClick,
            modifier = modifier,
            role = when (role) {
                AppButtonRole.Primary -> GlassDialogButtonRole.Primary
                AppButtonRole.Destructive -> GlassDialogButtonRole.Destructive
                AppButtonRole.Normal -> GlassDialogButtonRole.Normal
            },
        ) {
            Text(text = text, style = AppTheme.textStyles.button)
        }
    } else {
        val colors = when (role) {
            AppButtonRole.Primary -> TextButtonColors(
                color = AppTheme.colorScheme.primary,
                disabledColor = AppTheme.colorScheme.primaryContainer,
                textColor = AppTheme.colorScheme.onPrimary,
                disabledTextColor = AppTheme.colorScheme.onPrimaryContainer,
            )

            AppButtonRole.Destructive -> TextButtonColors(
                color = AppTheme.colorScheme.error,
                disabledColor = AppTheme.colorScheme.errorContainer,
                textColor = AppTheme.colorScheme.onError,
                disabledTextColor = AppTheme.colorScheme.onErrorContainer,
            )

            AppButtonRole.Normal -> null
        }
        if (colors == null) {
            TextButton(text = text, onClick = onClick, modifier = modifier)
        } else {
            TextButton(text = text, onClick = onClick, modifier = modifier, colors = colors)
        }
    }
}

/** 底部弹层：glass 模式采样页面层。 */
@Composable
fun AppBottomSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = BottomSheetDefaults.insideMargin,
    startAction: (@Composable () -> Unit)? = null,
    endAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    if (isCoui()) {
        val panel = io.github.tanakalun.llyfr.ui.components.coui.panelBlur(io.github.suqi8.coui.kmp.blur.MaterialBlurDefaults::bottomSheet)
        io.github.suqi8.coui.kmp.overlay.OverlayBottomSheet(
            show = show, modifier = modifier, title = title, insideMargin = insideMargin,
            startAction = startAction, endAction = endAction,
            backgroundModifier = panel?.backgroundModifier ?: Modifier,
            backgroundColor = panel?.backgroundColor ?: AppTheme.colorScheme.panelBackground,
            materialStroke = panel != null,
            onDismissRequest = onDismissRequest, content = content,
        )
    } else if (isGlassEffectActive()) {
        GlassBottomSheet(
            show = show,
            backdrop = LocalPageBackdrop.current?.miuix,
            onDismissRequest = onDismissRequest,
            title = title,
            modifier = modifier,
            insideMargin = insideMargin,
            startAction = startAction,
            endAction = endAction,
        ) {
            content()
        }
    } else {
        OverlayBottomSheet(
            show = show,
            modifier = modifier,
            title = title,
            insideMargin = insideMargin,
            startAction = startAction,
            endAction = endAction,
            onDismissRequest = onDismissRequest,
        ) {
            content()
        }
    }
}

/** 对话框内的提示文本排版辅助。 */
@Composable
fun AppDialogNotice(text: String, color: Color = AppTheme.colorScheme.error) {
    Text(
        text = text,
        style = AppTheme.textStyles.footnote1,
        color = color,
        textAlign = TextAlign.Start,
    )
}

/** Page actions describe intent; the selected library owns their layout and spacing. */
data class AppDialogAction(val text: String, val onClick: () -> Unit, val role: AppButtonRole = AppButtonRole.Normal)

@Composable
fun AppDialogActions(actions: List<AppDialogAction>, modifier: Modifier = Modifier) {
    if (isCoui()) {
        fun AppDialogAction.native() = io.github.suqi8.coui.kmp.layout.DialogButtonBarAction(
            text = text, recommended = role == AppButtonRole.Primary, onClick = onClick,
        )
        val normal = actions.filter { it.role == AppButtonRole.Normal }
        Column(modifier) {
            normal.dropLast(1).forEach { action ->
                io.github.suqi8.coui.kmp.layout.DialogButtonBar(negative = action.native(), positive = null)
            }
            io.github.suqi8.coui.kmp.layout.DialogButtonBar(
                negative = normal.lastOrNull()?.native(),
                positive = actions.firstOrNull { it.role == AppButtonRole.Primary }?.native(),
                neutral = actions.firstOrNull { it.role == AppButtonRole.Destructive }?.native(),
            )
        }
    } else {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val paired = actions.size == 2 || (actions.size == 3 && actions.count { it.role == AppButtonRole.Normal } == 1)
            if (paired) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    actions.take(2).forEach { action ->
                        AppDialogButton(action.text, action.onClick, Modifier.weight(1f), action.role)
                    }
                }
                actions.drop(2).forEach { action ->
                    AppDialogButton(action.text, action.onClick, Modifier.fillMaxWidth(), action.role)
                }
            } else actions.forEach { action ->
                AppDialogButton(action.text, action.onClick, Modifier.fillMaxWidth(), action.role)
            }
        }
    }
}
