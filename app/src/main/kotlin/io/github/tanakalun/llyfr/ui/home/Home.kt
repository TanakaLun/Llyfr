package io.github.tanakalun.llyfr.ui.home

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
import io.github.tanakalun.llyfr.ui.components.AppMainNavigationBar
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
fun Home(
    navigationItems: List<NavigationItem>,
    mainPagerState: MainPagerState,
    onEditNote: (String) -> Unit,
    onEditChecklist: (String) -> Unit,
    onEditTodo: (String) -> Unit,
    onCreateNote: () -> Unit,
    onCreateChecklist: () -> Unit,
    onCreateTodo: () -> Unit,
    onAboutClick: () -> Unit,
    settingsViewModel: SettingsViewModel = viewModel(factory = AppViewModelFactory),
) {
    val isWideScreen = LocalIsWideScreen.current
    val backdrop = rememberSurfaceBackdrop()
    val blurActive = isBlurEffectActive() && backdrop != null
    val glassActive = isGlassEffectActive()
    val barColor = if (blurActive) Color.Transparent else AppTheme.colorScheme.surface
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        settingsViewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                withDismissAction = true,
                duration = SnackbarDuration.Long,
            )
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/x-llyfr-backup"),
    ) { uri ->
        if (uri != null) settingsViewModel.onExportUri(uri)
        else settingsViewModel.onExportCancelled()
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) settingsViewModel.onImportUri(uri)
    }

    CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
        Scaffold(
            snackbarHost = {
                SnackbarHost(state = snackbarHostState)
            },
            bottomBar = {
                // 宽屏由左侧 rail 承担导航，隐藏底部导航条
                if (!isWideScreen) {
                    AppMainNavigationBar(
                        items = navigationItems, selectedIndex = mainPagerState.selectedPage,
                        onSelect = mainPagerState::animateToPage, backdrop = backdrop,
                    )
                }
            },
        ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().then(
                if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier
            ),
        ) {
            HorizontalPager(
                state = mainPagerState.pagerState,
                verticalAlignment = Alignment.Top,
            ) { page ->
                when (page) {
                    0 -> NotesListPage(
                        innerPadding = innerPadding,
                        onEditNote = onEditNote,
                        onEditChecklist = onEditChecklist,
                        onEditTodo = onEditTodo,
                        onCreateNote = onCreateNote,
                        onCreateChecklist = onCreateChecklist,
                        onCreateTodo = onCreateTodo,
                    )
                    1 -> SettingsPage(
                        innerPadding = innerPadding,
                        onAboutClick = onAboutClick,
                        onExportClick = {
                            settingsViewModel.onAskExportPassword()
                        },
                        onImportClick = {
                            importLauncher.launch(arrayOf("*/*"))
                        },
                        viewModel = settingsViewModel,
                    )
                }
            }
        }

        when (val dialog = uiState.backupDialog) {
            is BackupDialogState.ExportPassword -> ExportPasswordDialog(
                onConfirm = { password ->
                    settingsViewModel.onExportPasswordFilled(password)
                    val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
                    exportLauncher.launch("llyfr-$dateStr.mnbackup")
                },
                onDismiss = settingsViewModel::dismissBackupDialog,
            )
            is BackupDialogState.ImportPassword -> ImportPasswordDialog(
                onConfirm = settingsViewModel::onImportPasswordConfirmed,
                onDismiss = settingsViewModel::dismissBackupDialog,
            )
            is BackupDialogState.ImportConfirm -> ImportConfirmDialog(
                count = dialog.count,
                onConfirm = settingsViewModel::onImportConfirm,
                onDismiss = settingsViewModel::dismissBackupDialog,
            )
            BackupDialogState.None -> Unit
        }

        when (uiState.busyOp) {
            BusyOp.Export -> BusyDialog(stringResource(R.string.backup_export_busy))
            BusyOp.Import -> BusyDialog(stringResource(R.string.backup_import_busy))
            null -> Unit
        }
        }
    }
}

