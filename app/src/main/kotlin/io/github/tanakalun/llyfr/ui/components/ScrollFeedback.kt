package io.github.tanakalun.llyfr.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic as couiScrollEndHaptic
import top.yukonga.miuix.kmp.utils.scrollEndHaptic as miuixScrollEndHaptic

@Composable
fun Modifier.scrollEndHaptic(): Modifier = if (isCoui()) couiScrollEndHaptic() else miuixScrollEndHaptic()
