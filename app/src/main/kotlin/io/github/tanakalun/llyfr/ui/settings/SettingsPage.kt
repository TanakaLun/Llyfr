package io.github.tanakalun.llyfr.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tanakalun.llyfr.R
import io.github.tanakalun.llyfr.data.reminder.ReminderNotifier
import io.github.tanakalun.llyfr.data.reminder.ReminderScheduler
import io.github.tanakalun.llyfr.ui.util.adaptiveContentWindowInsets
import io.github.tanakalun.llyfr.ui.util.openExactAlarmSettings
import io.github.tanakalun.llyfr.ui.util.openNotificationSettings
import io.github.tanakalun.llyfr.LocalIsWideScreen
import io.github.tanakalun.llyfr.core.PowerSaveModeTracker
import io.github.tanakalun.llyfr.data.settings.SettingsStore
import io.github.tanakalun.llyfr.ui.components.AppDropdownPreference
import io.github.tanakalun.llyfr.ui.components.AppTopAppBar
import io.github.tanakalun.llyfr.ui.components.rememberSurfaceBackdrop
import io.github.tanakalun.llyfr.ui.components.layerBackdrop
import io.github.tanakalun.llyfr.ui.components.PreferenceGroup
import io.github.tanakalun.llyfr.ui.components.AppScrollBehavior
import io.github.tanakalun.llyfr.ui.components.Scaffold
import io.github.tanakalun.llyfr.ui.components.SmallTitle
import io.github.tanakalun.llyfr.ui.components.ArrowPreference
import io.github.tanakalun.llyfr.ui.components.SwitchPreference
import io.github.tanakalun.llyfr.ui.AppTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

private val PaletteStyleOptions = ThemePaletteStyle.entries.map { it.name }
private val ColorSpecOptions = ThemeColorSpec.entries.map { it.name }

@Composable
private fun colorModeOptions(): List<String> = listOf(
    stringResource(R.string.color_mode_system),
    stringResource(R.string.color_mode_light),
    stringResource(R.string.color_mode_dark),
    stringResource(R.string.color_mode_monet_system),
    stringResource(R.string.color_mode_monet_light),
    stringResource(R.string.color_mode_monet_dark),
)

@Composable
private fun keyColorOptions(): List<String> = listOf(
    stringResource(R.string.key_color_default),
    stringResource(R.string.key_color_blue),
    stringResource(R.string.key_color_green),
    stringResource(R.string.key_color_purple),
    stringResource(R.string.key_color_yellow),
    stringResource(R.string.key_color_orange),
    stringResource(R.string.key_color_pink),
    stringResource(R.string.key_color_teal),
)

@Composable
private fun languageOptions(): List<String> = listOf(
    stringResource(R.string.lang_system),
    stringResource(R.string.lang_en),
    stringResource(R.string.lang_zh),
    stringResource(R.string.lang_zh_rTW),
    stringResource(R.string.lang_ja),
)

@Composable
private fun blurStyleOptions(): List<String> = listOf(
    stringResource(R.string.blur_style_gaussian),
    stringResource(R.string.blur_style_progressive),
)

@Composable
private fun materialEffectOptions(): List<String> = listOf(
    stringResource(R.string.effect_none),
    stringResource(R.string.effect_blur),
    stringResource(R.string.effect_glass),
)

@Composable
private fun navbarPositionOptions(): List<String> = listOf(
    stringResource(R.string.navbar_position_center),
    stringResource(R.string.navbar_position_start),
    stringResource(R.string.navbar_position_end),
)

@Composable
fun SettingsPage(
    innerPadding: PaddingValues,
    onAboutClick: () -> Unit,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    viewModel: SettingsViewModel,
) {
    val context = LocalContext.current
    val isWideScreen = LocalIsWideScreen.current
    val backdrop = rememberSurfaceBackdrop()
    val powerSave by PowerSaveModeTracker.isPowerSaveMode.collectAsStateWithLifecycle()
    val topAppBarScrollBehavior = AppScrollBehavior()
    val ColorModeOptions = colorModeOptions()
    val KeyColorOptions = keyColorOptions()
    val LanguageOptions = languageOptions()
    val MaterialEffectOptions = materialEffectOptions()
    val BlurStyleOptions = blurStyleOptions()
    val NavbarPositionOptions = navbarPositionOptions()

    val colorMode = SettingsStore.colorMode
    val keyColorIndex = SettingsStore.keyColorIndex
    val paletteStyle = SettingsStore.paletteStyle
    val colorSpec = SettingsStore.colorSpec
    val materialEffect = SettingsStore.materialEffect
    val blurStyle = SettingsStore.blurStyle
    val language = SettingsStore.language
    val useFloatingNavbar = SettingsStore.useFloatingNavbar
    val floatingNavbarPosition = SettingsStore.floatingNavbarPosition
    val showSearchBar = SettingsStore.showSearchBar
    val enterCreatesItem = SettingsStore.enterCreatesItem
    val codeBlockWrap = SettingsStore.codeBlockWrap
    val encryptNotes = SettingsStore.encryptNotes
    val saveOnBack = SettingsStore.saveOnBack
    val swipeBackEnabled = SettingsStore.swipeBackEnabled
    val reminderNotifStyle = SettingsStore.reminderNotifStyle

    // 权限状态在从系统设置返回后需要刷新（ON_RESUME），否则页面会一直显示旧值。
    val lifecycleOwner = LocalLifecycleOwner.current
    var notificationsEnabled by remember { mutableStateOf(ReminderNotifier.hasPermission(context)) }
    var exactAlarmAllowed by remember { mutableStateOf(ReminderScheduler.canScheduleExactAlarms(context)) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsEnabled = ReminderNotifier.hasPermission(context)
                exactAlarmAllowed = ReminderScheduler.canScheduleExactAlarms(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        contentWindowInsets = adaptiveContentWindowInsets(isWideScreen),
        topBar = {
            AppTopAppBar(
                title = stringResource(R.string.settings),
                backdrop = backdrop,
                defaultWindowInsetsPadding = !isWideScreen,
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
    ) { scaffoldPadding ->
        val topPadding = scaffoldPadding.calculateTopPadding()
        val bottomPadding = innerPadding.calculateBottomPadding()

        Box(
            modifier = Modifier.fillMaxSize().then(
                if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier
            ),
        ) {
            LazyColumn(
                modifier = Modifier
                    .scrollEndHaptic()
                    .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    top = topPadding,
                    bottom = bottomPadding + 12.dp,
                ),
            ) {
                item(key = "appearance") {
                    SmallTitle(text = stringResource(R.string.section_appearance))
                    PreferenceGroup(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        item { AppDropdownPreference(
                            title = stringResource(R.string.ui_style),
                            items = listOf("Miuix", "COUI"),
                            selectedIndex = if (SettingsStore.uiStyle == io.github.tanakalun.llyfr.ui.UiStyle.Coui) 1 else 0,
                            onSelectedIndexChange = { viewModel.updateUiStyle(if (it == 1) io.github.tanakalun.llyfr.ui.UiStyle.Coui else io.github.tanakalun.llyfr.ui.UiStyle.Miuix) },
                        ) }
                        item { AppDropdownPreference(
                            items = ColorModeOptions,
                            selectedIndex = colorMode,
                            title = stringResource(R.string.color_mode),
                            summary = stringResource(R.string.color_mode_summary),
                            onSelectedIndexChange = { viewModel.updateColorMode(it) },
                        ) }
                        if (colorMode in 3..5) {
                            item { AppDropdownPreference(
                                items = KeyColorOptions,
                                selectedIndex = keyColorIndex,
                                title = stringResource(R.string.key_color),
                                summary = stringResource(R.string.key_color_summary),
                                onSelectedIndexChange = { viewModel.updateKeyColorIndex(it) },
                            ) }
                        }
                        if (colorMode in 3..5 && keyColorIndex > 0) {
                            item { AppDropdownPreference(
                                items = PaletteStyleOptions,
                                selectedIndex = paletteStyle,
                                title = stringResource(R.string.palette_style),
                                summary = stringResource(R.string.palette_style_summary),
                                onSelectedIndexChange = { viewModel.updatePaletteStyle(it) },
                            ) }
                        }
                        if (colorMode in 3..5 && keyColorIndex > 0) {
                            item { AppDropdownPreference(
                                items = ColorSpecOptions,
                                selectedIndex = colorSpec,
                                title = stringResource(R.string.color_spec),
                                summary = stringResource(R.string.color_spec_summary),
                                onSelectedIndexChange = { viewModel.updateColorSpec(it) },
                            ) }
                        }
                        if (SettingsStore.uiStyle == io.github.tanakalun.llyfr.ui.UiStyle.Coui) {
                            item { AppDropdownPreference(
                                title = stringResource(R.string.material_effect),
                                items = listOf(stringResource(R.string.coui_material_none), stringResource(R.string.coui_material_blur)),
                                selectedIndex = if (SettingsStore.couiMaterialBlur) 1 else 0,
                                onSelectedIndexChange = { viewModel.updateCouiMaterialBlur(it == 1) },
                                enabled = !powerSave,
                                summary = if (powerSave) stringResource(R.string.blur_effect_power_save) else null,
                            ) }
                        } else {
                        item { AppDropdownPreference(
                            items = MaterialEffectOptions,
                            selectedIndex = materialEffect,
                            title = stringResource(R.string.material_effect),
                            summary = if (powerSave) {
                                stringResource(R.string.blur_effect_power_save)
                            } else {
                                stringResource(R.string.material_effect_summary)
                            },
                            onSelectedIndexChange = { viewModel.updateMaterialEffect(it) },
                            enabled = !powerSave,
                        ) }
                        item { AppDropdownPreference(
                            items = BlurStyleOptions,
                            selectedIndex = blurStyle,
                            title = stringResource(R.string.blur_style),
                            summary = stringResource(R.string.blur_style_summary),
                            onSelectedIndexChange = { viewModel.updateBlurStyle(it) },
                            enabled = materialEffect == SettingsStore.EFFECT_BLUR && !powerSave,
                        ) }
                        }
                        item { AppDropdownPreference(
                            items = LanguageOptions,
                            selectedIndex = language,
                            title = stringResource(R.string.language),
                            summary = stringResource(R.string.language_summary),
                            onSelectedIndexChange = { viewModel.updateLanguage(it) },
                        ) }
                    }
                }

                item(key = "navigation") {
                    SmallTitle(text = stringResource(R.string.section_navigation))
                    PreferenceGroup(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        item { SwitchPreference(
                            title = stringResource(R.string.floating_navbar),
                            summary = stringResource(R.string.floating_navbar_summary),
                            checked = useFloatingNavbar,
                            onCheckedChange = { viewModel.updateUseFloatingNavbar(it) },
                        ) }
                        item { SwitchPreference(
                            title = stringResource(R.string.edge_swipe_back),
                            summary = stringResource(R.string.edge_swipe_back_summary),
                            checked = swipeBackEnabled,
                            onCheckedChange = { viewModel.updateSwipeBackEnabled(it) },
                        ) }
                        if (useFloatingNavbar) {
                            item { AppDropdownPreference(
                                items = NavbarPositionOptions,
                                selectedIndex = floatingNavbarPosition,
                                title = stringResource(R.string.navbar_position),
                                summary = stringResource(R.string.navbar_position_summary),
                                onSelectedIndexChange = { viewModel.updateFloatingNavbarPosition(it) },
                            ) }
                        }
                    }
                }

                item(key = "notes") {
                    SmallTitle(text = stringResource(R.string.section_notes))
                    PreferenceGroup(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        item { SwitchPreference(
                            title = stringResource(R.string.search_bar),
                            summary = stringResource(R.string.search_bar_summary),
                            checked = showSearchBar,
                            onCheckedChange = { viewModel.updateShowSearchBar(it) },
                        ) }
                        item { SwitchPreference(
                            title = stringResource(R.string.enter_creates_item),
                            summary = stringResource(R.string.enter_creates_item_summary),
                            checked = enterCreatesItem,
                            onCheckedChange = { viewModel.updateEnterCreatesItem(it) },
                        ) }
                        item { SwitchPreference(
                            title = stringResource(R.string.code_block_wrap),
                            summary = stringResource(R.string.code_block_wrap_summary),
                            checked = codeBlockWrap,
                            onCheckedChange = { viewModel.updateCodeBlockWrap(it) },
                        ) }
                    }
                }

                item(key = "reminder") {
                    SmallTitle(text = stringResource(R.string.section_reminder))
                    PreferenceGroup(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        item { AppDropdownPreference(
                            items = listOf(
                                stringResource(R.string.notif_style_normal),
                                stringResource(R.string.notif_style_live),
                            ),
                            selectedIndex = reminderNotifStyle,
                            title = stringResource(R.string.notif_style_title),
                            summary = stringResource(R.string.notif_style_summary),
                            onSelectedIndexChange = { viewModel.updateReminderNotifStyle(it) },
                        ) }
                        item { ArrowPreference(
                            title = stringResource(R.string.notification_permission_title),
                            summary = stringResource(
                                if (notificationsEnabled) R.string.permission_granted else R.string.permission_denied,
                            ),
                            onClick = { context.openNotificationSettings() },
                        ) }
                        item { ArrowPreference(
                            title = stringResource(R.string.exact_alarm_title),
                            summary = stringResource(
                                if (exactAlarmAllowed) R.string.permission_granted else R.string.permission_denied,
                            ),
                            onClick = { context.openExactAlarmSettings() },
                        ) }
                    }
                }

                item(key = "data") {
                    SmallTitle(text = stringResource(R.string.section_data))
                    PreferenceGroup(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        item { SwitchPreference(
                            title = stringResource(R.string.encrypt_notes),
                            summary = stringResource(R.string.encrypt_notes_summary),
                            checked = encryptNotes,
                            onCheckedChange = { viewModel.updateEncryptNotes(it) },
                        ) }
                        item { SwitchPreference(
                            title = stringResource(R.string.save_on_back),
                            summary = stringResource(R.string.save_on_back_summary),
                            checked = saveOnBack,
                            onCheckedChange = { viewModel.updateSaveOnBack(it) },
                        ) }
                        item { ArrowPreference(
                            title = stringResource(R.string.export_data),
                            summary = stringResource(R.string.export_data_summary),
                            onClick = onExportClick,
                        ) }
                        item { ArrowPreference(
                            title = stringResource(R.string.import_data),
                            summary = stringResource(R.string.import_data_summary),
                            onClick = onImportClick,
                        ) }
                    }
                }

                item(key = "about") {
                    SmallTitle(text = stringResource(R.string.section_other))
                    PreferenceGroup(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        item { ArrowPreference(
                            title = stringResource(R.string.about),
                            summary = stringResource(R.string.about_summary),
                            onClick = onAboutClick,
                        ) }
                    }
                }
            }
        }
    }
}
