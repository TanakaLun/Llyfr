package io.github.tanakalun.llyfr.ui.components.coui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tanakalun.llyfr.BuildConfig
import io.github.tanakalun.llyfr.LocalNavigator
import io.github.tanakalun.llyfr.LocalIsWideScreen
import io.github.tanakalun.llyfr.R
import io.github.tanakalun.llyfr.ui.components.Scaffold
import io.github.tanakalun.llyfr.ui.components.rememberAppScrollBehavior
import io.github.tanakalun.llyfr.ui.components.AppTopAppBar
import io.github.tanakalun.llyfr.ui.navigation.Route
import io.github.tanakalun.llyfr.ui.util.BackNavigationIcon
import io.github.tanakalun.llyfr.ui.util.adaptiveContentWindowInsets
import io.github.suqi8.coui.kmp.basic.*
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.PreferenceCategory
import io.github.suqi8.coui.kmp.theme.COUITheme

/** Version hero and grouped details follow the COUI example's ColorOS About layout. */
@Composable
internal fun CouiAboutPage(scrollState: LazyListState, modifier: Modifier = Modifier) {
    val navigator = LocalNavigator.current
    val uriHandler = LocalUriHandler.current
    val scroll = rememberAppScrollBehavior()
    val colors = COUITheme.colorScheme
    val openSource = { uriHandler.openUri("https://github.com/TanakaLun/Llyfr") }
    Scaffold(modifier = modifier,
        contentWindowInsets = adaptiveContentWindowInsets(LocalIsWideScreen.current),
        topBar = { AppTopAppBar(stringResource(R.string.about), backdrop = null, scrollBehavior = scroll,
            large = !LocalIsWideScreen.current, navigationIcon = { BackNavigationIcon({ navigator.pop() }) }) },
    ) { padding ->
        LazyColumn(state = scrollState, modifier = Modifier.fillMaxSize().nestedScroll(scroll.nestedScrollConnection),
            contentPadding = padding) {
            item(key = "hero") {
                // Brand artwork deliberately keeps white lettering over the accent gradient.
                Box(Modifier.padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 16.dp)
                    .fillMaxWidth().height(240.dp).clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(colors.violet, colors.primary, colors.cyan))),
                    contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Llyfr", color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.SemiBold)
                        Text("v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", color = Color.White.copy(alpha = .85f), style = COUITheme.textStyles.bodyM)
                        TextButton(stringResource(R.string.view_source), onClick = openSource,
                            modifier = Modifier.padding(top = 20.dp), minHeight = 40.dp,
                            colors = ButtonDefaults.textButtonColorsTransparent(textColor = Color.White))
                    }
                }
            }
            item(key = "details") {
                PreferenceCategory(title = stringResource(R.string.about))
                Card(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
                    CardListGroup {
                        item { BasicComponent(title = stringResource(R.string.app_name), endActions = { Text("Llyfr", color = colors.labelTertiary) }) }
                        item { BasicComponent(title = stringResource(R.string.ui_style), endActions = { Text("COUI", color = colors.labelTertiary) }) }
                    }
                }
            }
            item(key = "links") {
                Card(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
                    CardListGroup {
                        item { ArrowPreference(title = stringResource(R.string.view_source), endActions = { Text("GitHub", color = colors.labelTertiary) }, onClick = openSource) }
                    }
                }
                PreferenceCategory(title = stringResource(R.string.license))
                Card(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
                    CardListGroup {
                        item { ArrowPreference(title = stringResource(R.string.license), endActions = { Text("Apache-2.0", color = colors.labelTertiary) }, onClick = { uriHandler.openUri("https://www.apache.org/licenses/LICENSE-2.0.txt") }) }
                        item { ArrowPreference(title = stringResource(R.string.third_party_licenses), onClick = { navigator.push(Route.License) }) }
                    }
                }
            }
        }
    }
}
