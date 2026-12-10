package io.github.tanakalun.llyfr.ui.components

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.tanakalun.llyfr.R
import io.github.suqi8.coui.kmp.basic.topAppBarSearchContent
import io.github.suqi8.coui.kmp.basic.topAppBarSearchResults

class AppSearchState internal constructor(internal val coui: io.github.suqi8.coui.kmp.basic.TopAppBarSearchState, internal val active: Boolean)

@Composable
fun rememberAppSearchState(active: Boolean): AppSearchState {
    val native = io.github.suqi8.coui.kmp.basic.rememberTopAppBarSearchState(active)
    return remember(native, active) { AppSearchState(native, active) }
}

@Composable
fun AppSearchField(query: String, onQueryChange: (String) -> Unit, expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit, label: String, modifier: Modifier = Modifier,
    onSearch: (String) -> Unit = {},
) {
    if (isCoui()) io.github.suqi8.coui.kmp.basic.TopAppBarSearchBar(
        query, onQueryChange, expanded, onExpandedChange, stringResource(R.string.cancel),
        modifier = modifier, label = label, onSearch = onSearch,
    ) else top.yukonga.miuix.kmp.basic.InputField(
        query = query, onQueryChange = onQueryChange, expanded = expanded,
        onExpandedChange = onExpandedChange, label = label, modifier = modifier, onSearch = onSearch,
    )
}

/** Keep the same list and its owner through the native search transition and style changes. */
@Composable
fun Modifier.appSearchContent(state: AppSearchState): Modifier = if (!isCoui()) this
    else if (state.active) topAppBarSearchResults(state.coui) else topAppBarSearchContent(state.coui)
