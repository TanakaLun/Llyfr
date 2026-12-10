package io.github.tanakalun.llyfr

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import io.github.tanakalun.llyfr.ui.AppTheme
import io.github.tanakalun.llyfr.ui.UiStyle
import io.github.tanakalun.llyfr.ui.components.Scaffold
import io.github.tanakalun.llyfr.ui.components.Text
import io.github.tanakalun.llyfr.ui.components.TextField
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Exercises actual native theme and nested Scaffold replacement, including state inside slots. */
class UiSwitchStateTest {
    @get:Rule val compose = createComposeRule()

    @Test fun textStateSyncDoesNotEchoModelUpdatesOrLoseSelectionOnSwitch() {
        val style = mutableStateOf(UiStyle.Miuix)
        val model = mutableStateOf("initial")
        var changes = 0
        compose.setContent {
            AppTheme(uiStyle = style.value) {
                TextField(model.value, { model.value = it; changes++ }, Modifier.testTag("input"))
            }
        }
        compose.runOnIdle { model.value = "loaded draft" }
        compose.onNodeWithTag("input").assertTextContains("loaded draft")
        compose.runOnIdle { assertEquals(0, changes) }
        compose.onNodeWithTag("input").performTextReplacement("edited draft")
        compose.runOnIdle {
            assertEquals("edited draft", model.value)
            assertEquals(1, changes)
        }
        compose.onNodeWithTag("input").performTextInputSelection(androidx.compose.ui.text.TextRange(2, 5))
        compose.onNodeWithTag("input").assert(
            SemanticsMatcher.expectValue(
                androidx.compose.ui.semantics.SemanticsProperties.TextSelectionRange,
                androidx.compose.ui.text.TextRange(2, 5),
            ),
        )
        compose.runOnIdle { style.value = UiStyle.Coui }
        compose.onNodeWithTag("input").assertTextContains("edited draft").assert(
            SemanticsMatcher.expectValue(
                androidx.compose.ui.semantics.SemanticsProperties.TextSelectionRange,
                androidx.compose.ui.text.TextRange(2, 5),
            ),
        )
        compose.runOnIdle { assertEquals(1, changes) }
    }

    @Test fun repeatedSwitchKeepsDraftFiltersScrollAndEffects() {
        val style = mutableStateOf(UiStyle.Miuix)
        var loads = 0
        var disposals = 0
        var firstVisible: () -> Int = { -1 }
        compose.setContent {
            AppTheme(uiStyle = style.value) {
                Scaffold(topBar = {
                    var query by remember { mutableStateOf("search") }
                    TextField(query, { query = it }, Modifier.testTag("search"))
                }) { outerPadding ->
                    Scaffold(modifier = Modifier.padding(outerPadding)) { innerPadding ->
                        var draft by remember { mutableStateOf("draft") }
                        val filter by remember { mutableStateOf("todo:selected") }
                        val scroll = rememberLazyListState()
                        SideEffect { firstVisible = { scroll.firstVisibleItemIndex } }
                        LaunchedEffect(Unit) { loads++ }
                        DisposableEffect(Unit) { onDispose { disposals++ } }
                        Column(Modifier.padding(innerPadding)) {
                            TextField(draft, { draft = it }, Modifier.testTag("draft"))
                            Text(filter, Modifier.testTag("filter"))
                            LazyColumn(state = scroll, modifier = Modifier.testTag("list")) {
                                items(100) { Text("Note $it") }
                            }
                        }
                    }
                }
            }
        }
        compose.onNodeWithTag("draft").performTextReplacement("unsaved rich text draft")
        compose.onNodeWithTag("search").performTextReplacement("retained query")
        compose.onNodeWithTag("list").performScrollToIndex(40)
        val previousIndex = compose.runOnIdle { firstVisible() }
        repeat(6) { iteration ->
            compose.runOnIdle { style.value = if (iteration % 2 == 0) UiStyle.Coui else UiStyle.Miuix }
            compose.onNodeWithTag("draft").assertTextContains("unsaved rich text draft")
            compose.onNodeWithTag("search").assertTextContains("retained query")
            compose.onNodeWithTag("filter").assertTextEquals("todo:selected")
            compose.runOnIdle {
                assertEquals(previousIndex, firstVisible())
                assertEquals(1, loads)
                assertEquals(0, disposals)
            }
        }
    }
}
