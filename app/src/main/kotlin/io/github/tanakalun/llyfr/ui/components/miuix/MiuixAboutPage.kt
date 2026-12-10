package io.github.tanakalun.llyfr.ui.components.miuix

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tanakalun.llyfr.BuildConfig
import io.github.tanakalun.llyfr.ui.util.adaptiveContentWindowInsets
import io.github.tanakalun.llyfr.LocalIsWideScreen
import io.github.tanakalun.llyfr.LocalNavigator
import io.github.tanakalun.llyfr.ui.navigation.Route
import io.github.tanakalun.llyfr.R
import io.github.tanakalun.llyfr.ui.components.AppBottomSheet
import io.github.tanakalun.llyfr.ui.components.AppDropdownPreference
import io.github.tanakalun.llyfr.ui.components.PinScrollBehaviorToRest
import io.github.tanakalun.llyfr.ui.components.sheetCardColors
import io.github.tanakalun.llyfr.ui.components.isGlassEffectActive
import io.github.tanakalun.llyfr.ui.components.LocalPageBackdrop
import io.github.tanakalun.llyfr.ui.isInDarkTheme
import io.github.tanakalun.llyfr.ui.components.miuix.BlurredBar
import io.github.tanakalun.llyfr.ui.components.rememberSurfaceBackdrop
import io.github.tanakalun.llyfr.ui.components.blend.ColorBlendToken
import io.github.tanakalun.llyfr.ui.components.effect.BgEffectBackground
import io.github.tanakalun.llyfr.ui.util.BackNavigationIcon
import io.github.tanakalun.llyfr.ui.components.Card
import io.github.tanakalun.llyfr.ui.components.CardDefaults
import io.github.tanakalun.llyfr.ui.components.AppScrollBehavior
import io.github.tanakalun.llyfr.ui.components.Scaffold
import io.github.tanakalun.llyfr.ui.components.ScrollBehavior
import io.github.tanakalun.llyfr.ui.components.Text
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurBlendMode
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import io.github.tanakalun.llyfr.ui.components.layerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import io.github.tanakalun.llyfr.ui.components.ArrowPreference
import io.github.tanakalun.llyfr.ui.components.SwitchPreference
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.material.GlassDefaults
import io.github.tanakalun.llyfr.ui.AppTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import io.github.tanakalun.llyfr.ui.isInDarkTheme
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.BlendMode as ComposeBlendMode

@Composable
internal fun MiuixAboutPage() {
    val navigator = LocalNavigator.current
    val isWideScreen = LocalIsWideScreen.current
    val topAppBarScrollBehavior = AppScrollBehavior()
    val lazyListState = rememberLazyListState()

    val scrollProgress by remember {
        derivedStateOf {
            when {
                lazyListState.firstVisibleItemIndex > 0 -> 1f
                else -> {
                    val spacer = lazyListState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == "logoSpacer" }
                    if (spacer != null && spacer.size > 0) {
                        (lazyListState.firstVisibleItemScrollOffset.toFloat() / spacer.size).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                }
            }
        }
    }

    val backdrop = rememberSurfaceBackdrop()
    val collapsed by remember { derivedStateOf { scrollProgress == 1f } }
    val blurActive by remember(backdrop) { derivedStateOf { backdrop != null && scrollProgress == 1f } }
    CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
    Scaffold(
        contentWindowInsets = adaptiveContentWindowInsets(isWideScreen),
        topBar = {
            val titleAlpha = {
                ((scrollProgress - 0.35f) / 0.65f).coerceIn(0f, 1f)
            }
            if (isGlassEffectActive()) {
                PinScrollBehaviorToRest(topAppBarScrollBehavior)
                GlassTopAppBar(
                    title = stringResource(R.string.about),
                    isContentScrolled = collapsed,
                    backdrop = requireNotNull(backdrop).miuix,
                    scrollBehavior = topAppBarScrollBehavior.miuix,
                    expandable = false,
                    progressiveBlur = true,
                    style = GlassDefaults.style(isInDarkTheme()),
                    defaultWindowInsetsPadding = false,
                    titleAlpha = titleAlpha,
                    backgroundAlpha = { if (collapsed) 1f else 0f },
                    navigationIcon = {
                        BackNavigationIcon(onClick = { navigator.pop() })
                    },
                )
            } else {
                val barColor = if (blurActive) {
                    Color.Transparent
                } else {
                    if (collapsed) AppTheme.colorScheme.surface else Color.Transparent
                }
                val titleColor = AppTheme.colorScheme.onSurface.copy(alpha = titleAlpha())
                BlurredBar(
                    backdrop = backdrop,
                    blurActive = blurActive,
                    scrollBehavior = topAppBarScrollBehavior,
                ) {
                    SmallTopAppBar(
                        title = stringResource(R.string.about),
                        scrollBehavior = topAppBarScrollBehavior.miuix,
                        color = barColor,
                        titleColor = titleColor,
                        defaultWindowInsetsPadding = false,
                        navigationIcon = {
                            BackNavigationIcon(onClick = { navigator.pop() })
                        },
                    )
                }
            }
        },
    ) { scaffoldPadding ->
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            AboutContent(
                padding = PaddingValues(
                    top = scaffoldPadding.calculateTopPadding(),
                    bottom = scaffoldPadding.calculateBottomPadding(),
                ),
                topAppBarScrollBehavior = topAppBarScrollBehavior,
                lazyListState = lazyListState,
                scrollProgressProvider = { scrollProgress },
                navigator = navigator,
            )
        }
    }
}

}

@Composable
private fun AboutContent(
    padding: PaddingValues,
    topAppBarScrollBehavior: ScrollBehavior,
    lazyListState: androidx.compose.foundation.lazy.LazyListState,
    scrollProgressProvider: () -> Float,
    navigator: io.github.tanakalun.llyfr.ui.navigation.Navigator,
) {
    val uriHandler = LocalUriHandler.current
    val isWideScreen = LocalIsWideScreen.current

    val backdrop = rememberSurfaceBackdrop()
    var isOs3Effect by remember { mutableStateOf(true) }
    var showTextureSet by remember { mutableStateOf(false) }
    var blurRadius by remember { mutableFloatStateOf(60f) }
    var noiseCoefficient by remember { mutableFloatStateOf(BlurDefaults.NoiseCoefficient) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    val scrollPadding = PaddingValues(
        top = padding.calculateTopPadding(),
        start = if (isWideScreen) 0.dp else WindowInsets.displayCutout.asPaddingValues().calculateLeftPadding(LayoutDirection.Ltr),
        end = WindowInsets.displayCutout.asPaddingValues().calculateRightPadding(LayoutDirection.Ltr),
    )
    val logoPadding = PaddingValues(
        top = padding.calculateTopPadding() + 40.dp,
        start = if (isWideScreen) 0.dp else WindowInsets.displayCutout.asPaddingValues().calculateLeftPadding(LayoutDirection.Ltr),
        end = WindowInsets.displayCutout.asPaddingValues().calculateRightPadding(LayoutDirection.Ltr),
    )

    val isInDark = isInDarkTheme()
    val dynamicBackground = remember { mutableStateOf(isRuntimeShaderSupported()) }
    val isFullScreenBackground = remember { mutableStateOf(true) }

    val cardBlend = if (isInDark) ColorBlendToken.Overlay_Thin_Light else ColorBlendToken.Pured_Regular_Light
    val logoBlend = remember(isInDark) {
        if (isInDark) {
            listOf(
                BlendColorEntry(Color(0xe6a1a1a1), BlurBlendMode.ColorDodge),
                BlendColorEntry(Color(0x4de6e6e6), BlurBlendMode.LinearLight),
                BlendColorEntry(Color(0xff1af500), BlurBlendMode.Lab),
            )
        } else {
            listOf(
                BlendColorEntry(Color(0xcc4a4a4a), BlurBlendMode.ColorBurn),
                BlendColorEntry(Color(0xff4f4f4f), BlurBlendMode.LinearLight),
                BlendColorEntry(Color(0xff1af200), BlurBlendMode.Lab),
            )
        }
    }

    val density = LocalDensity.current
    var logoHeightDp by remember { mutableStateOf(300.dp) }

    BgEffectBackground(
        dynamicBackground = dynamicBackground.value,
        isOs3Effect = isOs3Effect,
        isFullSize = isFullScreenBackground.value,
        modifier = Modifier.fillMaxSize(),
        bgModifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier,
        alpha = { 1f - scrollProgressProvider() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = logoPadding.calculateTopPadding() + 52.dp,
                    start = logoPadding.calculateLeftPadding(LayoutDirection.Ltr),
                    end = logoPadding.calculateRightPadding(LayoutDirection.Ltr),
                )
                .onSizeChanged { size ->
                    with(density) { logoHeightDp = size.height.toDp() }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 桌面 adaptive icon 以 1.5 倍绘制图层，About 页保持同尺度（见下方 Image）
            val iconSize = 88.dp
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(iconSize)
                    .graphicsLayer {
                        val iconProgress = ((scrollProgressProvider() - 0.35f) / 0.15f).coerceIn(0f, 1f)
                        alpha = 1 - iconProgress
                        scaleX = 1 - (iconProgress * 0.05f)
                        scaleY = 1 - (iconProgress * 0.05f)
                    }
                    // HyperOS 超椭圆裁剪 + 底色，曲率与 miuix Card 一致
                    .squircleSurface(
                        color = colorResource(R.color.launcher_background),
                        cornerRadius = CardDefaults.CornerRadius,
                    ),
            ) {
                Image(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // 桌面 adaptive icon 以 1.5 倍绘制图层（DEFAULT_VIEWPORT_SCALE），
                            // 这里保持一致，让 About 页图标与桌面显示同尺度
                            scaleX = 1.5f
                            scaleY = 1.5f
                        },
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                )
            }
            Text(
                modifier = Modifier.padding(top = 12.dp, bottom = 5.dp)
                    .graphicsLayer {
                        val projectNameProgress = ((scrollProgressProvider() - 0.20f) / 0.15f).coerceIn(0f, 1f)
                        alpha = 1 - projectNameProgress
                        scaleX = 1 - (projectNameProgress * 0.05f)
                        scaleY = 1 - (projectNameProgress * 0.05f)
                    }
                    .then(
                        if (backdrop != null) {
                            Modifier
                                .textureBlur(
                                    backdrop = requireNotNull(backdrop).miuix,
                                    shape = RoundedCornerShape(16.dp),
                                    blurRadius = 150f,
                                    noiseCoefficient = noiseCoefficient,
                                    colors = BlurDefaults.blurColors(
                                        blendColors = logoBlend,
                                    ),
                                    contentBlendMode = ComposeBlendMode.DstIn,
                                )
                        } else {
                            Modifier
                        },
                    ),
                text = "Llyfr",
                color = AppTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 35.sp,
            )
            Text(
                modifier = Modifier.fillMaxWidth()
                    .graphicsLayer {
                        val versionCodeProgress = ((scrollProgressProvider() - 0.05f) / 0.15f).coerceIn(0f, 1f)
                        alpha = 1 - versionCodeProgress
                        scaleX = 1 - (versionCodeProgress * 0.05f)
                        scaleY = 1 - (versionCodeProgress * 0.05f)
                    },
                color = AppTheme.colorScheme.onSurfaceVariantSummary,
                text = "v${BuildConfig.VERSION_NAME}",
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
        }

        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize()
                .scrollEndHaptic()
                .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                top = scrollPadding.calculateTopPadding(),
                start = scrollPadding.calculateLeftPadding(LayoutDirection.Ltr),
                end = scrollPadding.calculateRightPadding(LayoutDirection.Ltr),
            ),
        ) {
            item(key = "logoSpacer") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(
                            logoHeightDp + 52.dp + logoPadding.calculateTopPadding() - scrollPadding.calculateTopPadding() + 126.dp,
                        )
                        .pointerInput(Unit) {
                            detectTapGestures {
                                showTextureSet = true
                            }
                        },
                    contentAlignment = Alignment.TopCenter,
                    content = { },
                )
            }

            item(key = "about") {
                Box {
                    Spacer(Modifier.fillParentMaxHeight())
                    Column(
                        modifier = Modifier.padding(bottom = scrollPadding.calculateBottomPadding()),
                    ) {
                        Card(
                            modifier = Modifier.padding(horizontal = 12.dp)
                                .then(
                                    if (backdrop != null) {
                                        Modifier
                                            .textureBlur(
                                                backdrop = requireNotNull(backdrop).miuix,
                                                shape = RoundedCornerShape(16.dp),
                                                blurRadius = blurRadius,
                                                noiseCoefficient = noiseCoefficient,
                                                colors = BlurDefaults.blurColors(
                                                    blendColors = cardBlend,
                                                    brightness = brightness,
                                                    contrast = contrast,
                                                    saturation = saturation,
                                                ),
                                            )
                                    } else {
                                        Modifier
                                    },
                                ),
                            colors = CardDefaults.defaultColors(
                                if (backdrop != null) Color.Transparent else AppTheme.colorScheme.surfaceContainer,
                                Color.Transparent,
                            ),
                        ) {
                            ArrowPreference(
                                title = stringResource(R.string.view_source),
                                endActions = {
                                    Text(
                                        text = "GitHub",
                                        fontSize = AppTheme.textStyles.body2.fontSize,
                                        color = AppTheme.colorScheme.onSurfaceVariantActions,
                                    )
                                },
                                onClick = { uriHandler.openUri("https://github.com/TanakaLun/Llyfr") },
                            )
                        }
                        Card(
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .padding(top = 12.dp)
                                .then(
                                    if (backdrop != null) {
                                        Modifier
                                            .textureBlur(
                                                backdrop = requireNotNull(backdrop).miuix,
                                                shape = RoundedCornerShape(16.dp),
                                                blurRadius = blurRadius,
                                                noiseCoefficient = noiseCoefficient,
                                                colors = BlurDefaults.blurColors(
                                                    blendColors = cardBlend,
                                                    brightness = brightness,
                                                    contrast = contrast,
                                                    saturation = saturation,
                                                ),
                                            )
                                    } else {
                                        Modifier
                                    },
                                ),
                            colors = CardDefaults.defaultColors(
                                if (backdrop != null) Color.Transparent else AppTheme.colorScheme.surfaceContainer,
                                Color.Transparent,
                            ),
                        ) {
                            ArrowPreference(
                                title = stringResource(R.string.license),
                                endActions = {
                                    Text(
                                        text = "Apache-2.0",
                                        fontSize = AppTheme.textStyles.body2.fontSize,
                                        color = AppTheme.colorScheme.onSurfaceVariantActions,
                                    )
                                },
                                onClick = {
                                    uriHandler.openUri("https://www.apache.org/licenses/LICENSE-2.0.txt")
                                },
                            )
                            ArrowPreference(
                                title = stringResource(R.string.third_party_licenses),
                                onClick = { navigator.push(Route.License) },
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    AppBottomSheet(
        show = showTextureSet,
        title = stringResource(R.string.background_effect),
        onDismissRequest = {
            showTextureSet = false
        },
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .scrollEndHaptic()
                .overScrollVertical(),
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp),
                    colors = sheetCardColors(),
                ) {
                val effectVariantOptions = listOf("OS2", "OS3")
                AppDropdownPreference(
                    title = stringResource(R.string.effect_variant),
                    items = effectVariantOptions,
                    selectedIndex = if (isOs3Effect) 1 else 0,
                    onSelectedIndexChange = { isOs3Effect = (it == 1) },
                )

                SwitchPreference(
                    title = stringResource(R.string.dynamic_background),
                    checked = dynamicBackground.value,
                    onCheckedChange = {
                        dynamicBackground.value = it
                    },
                )

                SwitchPreference(
                    title = stringResource(R.string.full_screen_background),
                    checked = isFullScreenBackground.value,
                    onCheckedChange = {
                        isFullScreenBackground.value = it
                    },
                )
                }
            }
            item { Spacer(modifier = Modifier.height(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())) }
        }
    }
}
