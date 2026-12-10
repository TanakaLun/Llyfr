package io.github.tanakalun.llyfr.ui.components

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.*
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.password as passwordSemantics
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.*
import io.github.tanakalun.llyfr.ui.AppTheme
import io.github.tanakalun.llyfr.ui.LocalContentColor
import io.github.tanakalun.llyfr.ui.LocalUiStyle
import io.github.tanakalun.llyfr.ui.UiStyle

@Composable
internal fun isCoui() = LocalUiStyle.current == UiStyle.Coui

@Composable
fun Text(text: String, modifier: Modifier = Modifier, color: Color = LocalContentColor.current, fontSize: TextUnit = TextUnit.Unspecified, fontStyle: FontStyle? = null, fontWeight: FontWeight? = null, fontFamily: FontFamily? = null, letterSpacing: TextUnit = TextUnit.Unspecified, textDecoration: TextDecoration? = null, textAlign: TextAlign? = null, lineHeight: TextUnit = TextUnit.Unspecified, overflow: TextOverflow = TextOverflow.Clip, softWrap: Boolean = true, maxLines: Int = Int.MAX_VALUE, minLines: Int = 1, onTextLayout: ((TextLayoutResult) -> Unit)? = null, style: TextStyle = AppTheme.textStyles.body1) {
    if (isCoui()) io.github.suqi8.coui.kmp.basic.Text(text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style)
    else top.yukonga.miuix.kmp.basic.Text(text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style)
}

@Composable
fun Icon(imageVector: ImageVector, contentDescription: String?, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    if (isCoui()) io.github.suqi8.coui.kmp.basic.Icon(imageVector = imageVector, contentDescription = contentDescription, modifier = modifier, tint = tint)
    else top.yukonga.miuix.kmp.basic.Icon(imageVector = imageVector, contentDescription = contentDescription, modifier = modifier, tint = tint)
}

@Composable
fun Checkbox(state: ToggleableState, onClick: (() -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) {
    if (isCoui()) io.github.suqi8.coui.kmp.basic.Checkbox(state = state, onClick = onClick, modifier = modifier, enabled = enabled)
    else top.yukonga.miuix.kmp.basic.Checkbox(state = state, onClick = onClick, modifier = modifier, enabled = enabled)
}

@Composable
fun NumberPicker(value: Int, onValueChange: (Int) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, range: IntRange = 0..10, label: (Int) -> String = { it.toString() }, unit: String = "", visibleItemCount: Int = 3, wrapAround: Boolean = true) {
    if (isCoui()) io.github.suqi8.coui.kmp.basic.NumberPicker(value = value, onValueChange = onValueChange, modifier = modifier, enabled = enabled, range = range, label = label, unit = unit, visibleItemCount = visibleItemCount, wrapAround = wrapAround)
    else top.yukonga.miuix.kmp.basic.NumberPicker(value = value, onValueChange = onValueChange, modifier = modifier, enabled = enabled, range = range, label = { label(it) + unit }, visibleItemCount = visibleItemCount, wrapAround = wrapAround)
}

@Composable
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    useLabelAsPlaceholder: Boolean = true,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = AppTheme.textStyles.body1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    password: Boolean = false,
) {
    val state = rememberAppTextFieldState(value, onValueChange)
    val style = LocalUiStyle.current
    val focusRequester = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    // The outgoing native field clears focus and collapses selection during disposal.
    // Capture before replacing it, then restore after the new field has been attached.
    val selectionBeforeSwitch = remember(style) { state.selection }
    val focusedBeforeSwitch = remember(style) { focused }
    LaunchedEffect(style) {
        if (focusedBeforeSwitch) focusRequester.requestFocus()
        state.edit { selection = selectionBeforeSwitch }
    }
    val inputModifier = modifier.focusRequester(focusRequester).onFocusChanged { focused = it.isFocused }
    val fieldModifier = if (password) inputModifier.semantics { passwordSemantics() } else inputModifier
    val lineLimits = if (singleLine) TextFieldLineLimits.SingleLine
        else TextFieldLineLimits.MultiLine(maxHeightInLines = maxLines)
    val mask = remember(password) {
        if (password) OutputTransformation { replace(0, length, "•".repeat(length)) } else null
    }
    if (isCoui()) io.github.suqi8.coui.kmp.basic.TextField(
        state = state, modifier = fieldModifier, label = label,
        useLabelAsPlaceholder = useLabelAsPlaceholder, enabled = enabled, readOnly = readOnly,
        textStyle = textStyle, keyboardOptions = keyboardOptions,
        lineLimits = lineLimits, outputTransformation = mask,
    ) else top.yukonga.miuix.kmp.basic.TextField(
        state = state, modifier = fieldModifier, label = label,
        useLabelAsPlaceholder = useLabelAsPlaceholder, enabled = enabled, readOnly = readOnly,
        textStyle = textStyle, keyboardOptions = keyboardOptions,
        lineLimits = lineLimits, outputTransformation = mask,
    )
}

@Composable
fun Icon(painter: androidx.compose.ui.graphics.painter.Painter, contentDescription: String?, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    if (isCoui()) io.github.suqi8.coui.kmp.basic.Icon(painter, contentDescription, modifier, tint)
    else top.yukonga.miuix.kmp.basic.Icon(painter, contentDescription, modifier, tint)
}

@Composable
fun IconButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable () -> Unit) {
    if (isCoui()) io.github.suqi8.coui.kmp.basic.IconButton(onClick, modifier, enabled, content = content)
    else top.yukonga.miuix.kmp.basic.IconButton(onClick, modifier, enabled, content = content)
}

@Immutable
data class CardColors(val color: Color, val contentColor: Color)
object CardDefaults {
    val CornerRadius = 16.dp
    @Composable fun defaultColors(color: Color = AppTheme.colorScheme.cardBackground, contentColor: Color = AppTheme.colorScheme.primaryText) = CardColors(color, contentColor)
}
@Composable
fun Card(modifier: Modifier = Modifier, colors: CardColors = CardDefaults.defaultColors(), onClick: (() -> Unit)? = null, onLongPress: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    // Keep remembered row content when the native card container changes.
    val latest by rememberUpdatedState(content)
    val body = remember { movableContentOf { Column { latest() } } }
    if (isCoui()) io.github.suqi8.coui.kmp.basic.Card(modifier = modifier,
        colors = io.github.suqi8.coui.kmp.basic.CardDefaults.defaultColors(colors.color, colors.contentColor),
        onClick = onClick, onLongPress = onLongPress) { body() }
    else top.yukonga.miuix.kmp.basic.Card(modifier = modifier,
        colors = top.yukonga.miuix.kmp.basic.CardDefaults.defaultColors(colors.color, colors.contentColor),
        onClick = onClick, onLongPress = onLongPress) { body() }
}

class PreferenceGroupScope internal constructor() {
    internal val rows = mutableListOf<@Composable () -> Unit>()
    fun item(content: @Composable () -> Unit) { rows.add(content) }
}
@Composable
fun PreferenceGroup(modifier: Modifier = Modifier, content: PreferenceGroupScope.() -> Unit) {
    val group = PreferenceGroupScope().apply(content)
    Card(modifier) {
        if (isCoui()) io.github.suqi8.coui.kmp.basic.CardListGroup {
            group.rows.forEach { row -> item { row() } }
        } else group.rows.forEach { it() }
    }
}
@Composable
fun SmallTitle(text: String, modifier: Modifier = Modifier) {
    if (isCoui()) io.github.suqi8.coui.kmp.preference.PreferenceCategory(title = text, modifier = modifier)
    else top.yukonga.miuix.kmp.basic.SmallTitle(text, modifier)
}
@Composable
fun SwitchPreference(checked: Boolean, onCheckedChange: (Boolean) -> Unit, title: String, modifier: Modifier = Modifier, summary: String? = null, enabled: Boolean = true) {
    if (isCoui()) io.github.suqi8.coui.kmp.preference.SwitchPreference(checked, onCheckedChange, title, modifier, summary = summary, enabled = enabled)
    else top.yukonga.miuix.kmp.preference.SwitchPreference(checked, onCheckedChange, title, modifier, summary = summary, enabled = enabled)
}
@Composable
fun ArrowPreference(title: String, modifier: Modifier = Modifier, summary: String? = null, startAction: (@Composable () -> Unit)? = null, endActions: @Composable RowScope.() -> Unit = {}, enabled: Boolean = true, onClick: (() -> Unit)? = null) {
    if (isCoui()) io.github.suqi8.coui.kmp.preference.ArrowPreference(title, modifier, summary = summary, startAction = startAction, endActions = endActions, enabled = enabled, onClick = onClick)
    else top.yukonga.miuix.kmp.preference.ArrowPreference(title, modifier, summary = summary, startAction = startAction, endActions = endActions, enabled = enabled, onClick = onClick)
}
@Immutable
data class TextButtonColors(val color: Color, val disabledColor: Color, val textColor: Color, val disabledTextColor: Color)
@Composable
fun TextButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, colors: TextButtonColors? = null) {
    if (isCoui()) {
        val native = colors?.let { io.github.suqi8.coui.kmp.basic.TextButtonColors(it.color, it.disabledColor, it.textColor, it.disabledTextColor) }
            ?: io.github.suqi8.coui.kmp.basic.ButtonDefaults.textButtonColors()
        io.github.suqi8.coui.kmp.basic.TextButton(text, onClick, modifier, enabled, colors = native)
    } else {
        val native = colors?.let { top.yukonga.miuix.kmp.basic.TextButtonColors(it.color, it.disabledColor, it.textColor, it.disabledTextColor) }
            ?: top.yukonga.miuix.kmp.basic.ButtonDefaults.textButtonColors()
        top.yukonga.miuix.kmp.basic.TextButton(text, onClick, modifier, enabled, colors = native)
    }
}
@Composable
fun FloatingActionButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (isCoui()) io.github.suqi8.coui.kmp.basic.FloatingActionButton(onClick, modifier, content = content)
    else top.yukonga.miuix.kmp.basic.FloatingActionButton(onClick, modifier, content = content)
}
object FloatingToolbarDefaults { val CornerRadius = 32.dp }
@Composable
fun FloatingToolbar(modifier: Modifier = Modifier, color: Color = AppTheme.colorScheme.cardBackground, cornerRadius: Dp = 20.dp, content: @Composable () -> Unit) {
    if (isCoui()) io.github.suqi8.coui.kmp.basic.FloatingToolbar(modifier = modifier, color = color, cornerRadius = cornerRadius, content = content)
    else top.yukonga.miuix.kmp.basic.FloatingToolbar(modifier = modifier, color = color, cornerRadius = cornerRadius, content = content)
}
@Composable
fun InfiniteProgressIndicator(modifier: Modifier = Modifier, color: Color = AppTheme.colorScheme.primary, size: Dp = 30.dp) {
    if (isCoui()) io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator(modifier = modifier, color = color, size = size)
    else top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator(modifier = modifier, color = color, size = size)
}

@Composable
fun Text(text: AnnotatedString, modifier: Modifier = Modifier, color: Color = Color.Unspecified, style: TextStyle = AppTheme.textStyles.body1, maxLines: Int = Int.MAX_VALUE) {
    BasicText(text = text, modifier = modifier, style = style.merge(TextStyle(color = if (color != Color.Unspecified) color else style.color.takeOrElse { LocalContentColor.current })), maxLines = maxLines)
}

@Composable
fun AppFloatingActionButton(onClick: () -> Unit, backdrop: AppBackdrop?, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (isGlassEffectActive()) top.yukonga.miuix.kmp.glass.GlassFloatingActionButton(
        onClick = onClick, backdrop = backdrop?.miuix, modifier = modifier, content = content,
    ) else FloatingActionButton(onClick, modifier, content)
}

@Composable
fun floatingActionContentColor(): Color = if (isGlassEffectActive()) AppTheme.colorScheme.primaryText else AppTheme.colorScheme.onPrimary
