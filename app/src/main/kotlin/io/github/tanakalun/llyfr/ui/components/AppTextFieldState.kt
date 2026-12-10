package io.github.tanakalun.llyfr.ui.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow

/** Keeps selection/composition outside the native UI branch and syncs with the shared state holder. */
@Composable
internal fun rememberAppTextFieldState(value: String, onValueChange: (String) -> Unit): TextFieldState {
    // Do not persist password buffers in a SavedState bundle. Business drafts belong to the ViewModel.
    val state = remember { TextFieldState(value) }
    val latestValue by rememberUpdatedState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    LaunchedEffect(value) {
        if (state.text.toString() != value) {
            state.edit { replace(0, length, value) }
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { text ->
            if (text != latestValue) latestOnValueChange(text)
        }
    }
    return state
}
