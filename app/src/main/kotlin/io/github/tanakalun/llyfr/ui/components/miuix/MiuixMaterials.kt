package io.github.tanakalun.llyfr.ui.components.miuix

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.tanakalun.llyfr.core.PowerSaveModeTracker
import io.github.tanakalun.llyfr.data.settings.SettingsStore
import io.github.tanakalun.llyfr.ui.components.AppIconButton
import io.github.tanakalun.llyfr.ui.components.isGlassEffectActive
import io.github.tanakalun.llyfr.ui.components.Icon
import io.github.tanakalun.llyfr.ui.components.IconButton
import io.github.tanakalun.llyfr.ui.components.ScrollBehavior
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.ProgressiveBlur
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.ChevronBackward
import top.yukonga.miuix.kmp.icon.extended.Back
import io.github.tanakalun.llyfr.ui.AppTheme

import io.github.tanakalun.llyfr.ui.components.AppBackdrop
import io.github.tanakalun.llyfr.ui.components.rememberAppBackdrop

object AppBlur {
    const val RADIUS = 18f
    const val SURFACE_ALPHA = 0.7f
    const val PROGRESSIVE_RADIUS = 10f
    const val PROGRESSIVE_SURFACE_ALPHA = 0.3f

    const val NAVBAR_RADIUS = 25f
    const val NAVBAR_SURFACE_ALPHA = 0.8f
    const val NAVBAR_FLOATING_SURFACE_ALPHA = 0.6f

    const val STYLE_GAUSSIAN = 0
    const val STYLE_PROGRESSIVE = 1

    @Composable
    fun barBlurActive(backdrop: AppBackdrop?): Boolean =
        SettingsStore.materialEffect == SettingsStore.EFFECT_BLUR && backdrop != null && !isPowerSave()
}

@Composable
fun isPowerSave(): Boolean =
    PowerSaveModeTracker.isPowerSaveMode.collectAsState().value

/** 兼容旧调用点：返回内容采样层（glass / blur 都可用，无质感时为 null）。 */
@Composable
fun rememberBlurBackdrop(): AppBackdrop? {
    val powerSave by PowerSaveModeTracker.isPowerSaveMode.collectAsState()
    if (io.github.tanakalun.llyfr.ui.components.isCoui() || SettingsStore.materialEffect == SettingsStore.EFFECT_NONE || powerSave || !isRuntimeShaderSupported()) return null
    val surfaceColor = AppTheme.colorScheme.surface
    return rememberAppBackdrop(surfaceColor)
}

@Composable
fun BlurredBar(
    backdrop: AppBackdrop?,
    blurActive: Boolean = backdrop != null,
    scrollBehavior: ScrollBehavior? = null,
    content: @Composable () -> Unit,
) {
    val enabled = blurActive && backdrop != null &&
        SettingsStore.materialEffect == SettingsStore.EFFECT_BLUR && !isPowerSave()
    val isProgressive = enabled && SettingsStore.blurStyle == AppBlur.STYLE_PROGRESSIVE
    val barBackgroundColor = AppTheme.colorScheme.surface

    Box(
        modifier = if (enabled && !isProgressive) {
            Modifier.textureBlur(
                backdrop = requireNotNull(backdrop).miuix,
                shape = RectangleShape,
                blurRadius = AppBlur.RADIUS,
                colors = BlurDefaults.blurColors(
                    blendColors = listOf(
                        BlendColorEntry(color = barBackgroundColor.copy(AppBlur.SURFACE_ALPHA)),
                    ),
                ),
            )
        } else {
            Modifier
        },
    ) {
        if (isProgressive) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        alpha = scrollBehavior?.miuix?.state
                            ?.let { (-it.contentOffset / 48.dp.toPx()).coerceIn(0f, 1f) }
                            ?: 1f
                    }
                    .progressiveTextureBlur(
                        backdrop = requireNotNull(backdrop).miuix,
                        shape = RectangleShape,
                        gradient = ProgressiveBlur.Top.copy(curve = 2.2f),
                        blurRadius = AppBlur.PROGRESSIVE_RADIUS,
                        colors = BlurDefaults.blurColors(
                            blendColors = listOf(
                                BlendColorEntry(color = barBackgroundColor.copy(AppBlur.PROGRESSIVE_SURFACE_ALPHA)),
                            ),
                        ),
                    ),
            )
        }
        content()
    }
}

