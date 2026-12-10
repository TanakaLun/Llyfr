package io.github.tanakalun.llyfr.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.squircle.squircleBackground as miuixBackground
import io.github.suqi8.coui.kmp.squircle.squircleBackground as couiBackground

@Composable
fun Modifier.appRoundedBackground(color: Color, cornerRadius: Dp): Modifier =
    if (isCoui()) couiBackground(color = color, cornerRadius = cornerRadius)
    else miuixBackground(color = color, cornerRadius = cornerRadius)
