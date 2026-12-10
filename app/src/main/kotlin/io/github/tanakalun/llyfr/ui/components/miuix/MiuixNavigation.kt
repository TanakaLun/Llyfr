package io.github.tanakalun.llyfr.ui.components.miuix

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.tanakalun.llyfr.R
import io.github.tanakalun.llyfr.core.AppViewModelFactory
import io.github.tanakalun.llyfr.LocalIsWideScreen
import io.github.tanakalun.llyfr.data.settings.SettingsStore
import io.github.tanakalun.llyfr.ui.components.AppNavigationBar
import io.github.tanakalun.llyfr.ui.components.LocalPageBackdrop
import io.github.tanakalun.llyfr.ui.components.isBlurEffectActive
import io.github.tanakalun.llyfr.ui.components.isGlassEffectActive
import io.github.tanakalun.llyfr.ui.components.rememberSurfaceBackdrop
import io.github.tanakalun.llyfr.ui.notes.NotesListPage
import io.github.tanakalun.llyfr.ui.settings.BackupDialogState
import io.github.tanakalun.llyfr.ui.settings.BusyDialog
import io.github.tanakalun.llyfr.ui.settings.BusyOp
import io.github.tanakalun.llyfr.ui.settings.ExportPasswordDialog
import io.github.tanakalun.llyfr.ui.settings.ImportConfirmDialog
import io.github.tanakalun.llyfr.ui.settings.ImportPasswordDialog
import io.github.tanakalun.llyfr.ui.settings.SettingsPage
import io.github.tanakalun.llyfr.ui.settings.SettingsViewModel
import io.github.tanakalun.llyfr.ui.components.miuix.AppBlur
import io.github.tanakalun.llyfr.ui.components.miuix.isPowerSave
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import io.github.tanakalun.llyfr.ui.components.FloatingToolbarDefaults
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import io.github.tanakalun.llyfr.ui.components.NavigationItem
import io.github.tanakalun.llyfr.ui.components.Scaffold
import io.github.tanakalun.llyfr.ui.components.SnackbarDuration
import io.github.tanakalun.llyfr.ui.components.SnackbarHost
import io.github.tanakalun.llyfr.ui.components.SnackbarHostState
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurDefaults
import io.github.tanakalun.llyfr.ui.components.AppBackdrop
import io.github.tanakalun.llyfr.ui.components.layerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import io.github.tanakalun.llyfr.ui.AppTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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