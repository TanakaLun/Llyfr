package io.github.tanakalun.llyfr.ui.components

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import io.github.tanakalun.llyfr.ui.LocalUiStyle
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** The queue belongs to the page, so replacing the native host cannot drop a pending message. */
class SnackbarHostState {
    internal class Message(val text: String, val dismiss: Boolean, val duration: SnackbarDuration) {
        val finished = CompletableDeferred<Unit>()
    }
    private val mutex = Mutex()
    internal var current by mutableStateOf<Message?>(null)
        private set
    suspend fun showSnackbar(message: String, withDismissAction: Boolean = false, duration: SnackbarDuration = SnackbarDuration.Short) {
        mutex.withLock {
            val request = Message(message, withDismissAction, duration)
            current = request
            try { request.finished.await() } finally { if (current === request) current = null }
        }
    }
}
enum class SnackbarDuration { Short, Long, Indefinite }

@Composable
fun SnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    val m = remember { top.yukonga.miuix.kmp.basic.SnackbarHostState() }
    val c = remember { io.github.suqi8.coui.kmp.basic.SnackbarHostState() }
    val style = LocalUiStyle.current
    val coui = isCoui()
    val message = state.current
    LaunchedEffect(message, style) {
        message ?: return@LaunchedEffect
        if (coui) c.showSnackbar(message.text, withDismissAction = message.dismiss, duration = when (message.duration) {
            SnackbarDuration.Short -> io.github.suqi8.coui.kmp.basic.SnackbarDuration.Short
            SnackbarDuration.Long -> io.github.suqi8.coui.kmp.basic.SnackbarDuration.Long
            SnackbarDuration.Indefinite -> io.github.suqi8.coui.kmp.basic.SnackbarDuration.Indefinite
        }) else m.showSnackbar(message.text, withDismissAction = message.dismiss, duration = when (message.duration) {
            SnackbarDuration.Short -> top.yukonga.miuix.kmp.basic.SnackbarDuration.Short
            SnackbarDuration.Long -> top.yukonga.miuix.kmp.basic.SnackbarDuration.Long
            SnackbarDuration.Indefinite -> top.yukonga.miuix.kmp.basic.SnackbarDuration.Indefinite
        })
        message.finished.complete(Unit)
    }
    if (coui) io.github.suqi8.coui.kmp.basic.SnackbarHost(c, modifier)
    else top.yukonga.miuix.kmp.basic.SnackbarHost(m, modifier)
}
