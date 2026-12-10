package io.github.tanakalun.llyfr.ui.components.miuix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import io.github.tanakalun.llyfr.ui.components.miuix.AppBlur
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import io.github.tanakalun.llyfr.ui.components.FloatingToolbarDefaults
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import io.github.tanakalun.llyfr.ui.components.NavigationItem
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurDefaults
import io.github.tanakalun.llyfr.ui.components.AppBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import io.github.tanakalun.llyfr.ui.AppTheme

@Composable
internal fun MiuixNavigationBar(
    navigationItems: List<NavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: AppBackdrop?,
    blurActive: Boolean,
    barColor: Color,
    useFloating: Boolean,
    floatingPosition: Int,
) {
    if (useFloating) {
        val floatingColor = if (blurActive) Color.Transparent else AppTheme.colorScheme.surfaceContainer
        val floatingShape = RoundedCornerShape(FloatingToolbarDefaults.CornerRadius)
        FloatingNavigationBar(
            color = floatingColor,
            horizontalAlignment = when (floatingPosition) {
                1 -> Alignment.Start
                2 -> Alignment.End
                else -> Alignment.CenterHorizontally
            },
            modifier = if (blurActive && backdrop != null) {
                Modifier.textureBlur(
                    backdrop = requireNotNull(backdrop).miuix,
                    shape = floatingShape,
                    blurRadius = AppBlur.NAVBAR_RADIUS,
                    colors = BlurDefaults.blurColors(
                        blendColors = listOf(
                            BlendColorEntry(
                                color = AppTheme.colorScheme.surfaceContainer.copy(AppBlur.NAVBAR_FLOATING_SURFACE_ALPHA),
                            ),
                        ),
                    ),
                )
            } else {
                Modifier
            },
        ) {
            navigationItems.forEachIndexed { index, item ->
                FloatingNavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { onSelect(index) },
                    icon = item.icon,
                    label = item.label,
                )
            }
        }
        return
    }

    Box(
        modifier = if (blurActive && backdrop != null) {
            Modifier.textureBlur(
                backdrop = requireNotNull(backdrop).miuix,
                shape = RectangleShape,
                blurRadius = AppBlur.NAVBAR_RADIUS,
                colors = BlurDefaults.blurColors(
                    blendColors = listOf(
                        BlendColorEntry(color = AppTheme.colorScheme.surface.copy(AppBlur.NAVBAR_SURFACE_ALPHA)),
                    ),
                ),
            )
        } else {
            Modifier
        },
    ) {
        NavigationBar(
            color = barColor,
        ) {
            navigationItems.forEachIndexed { index, item ->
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
