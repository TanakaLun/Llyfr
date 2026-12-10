package io.github.tanakalun.llyfr.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.tanakalun.llyfr.R
import io.github.tanakalun.llyfr.ui.components.AppButtonRole
import io.github.tanakalun.llyfr.ui.components.AppDialog
import io.github.tanakalun.llyfr.ui.components.AppDialogAction
import io.github.tanakalun.llyfr.ui.components.AppDialogActions
import io.github.tanakalun.llyfr.ui.components.InfiniteProgressIndicator
import io.github.tanakalun.llyfr.ui.components.Text
import io.github.tanakalun.llyfr.ui.components.TextField
import io.github.tanakalun.llyfr.ui.AppTheme

@Composable
internal fun ExportPasswordDialog(
    onConfirm: (CharArray) -> Unit,
    onDismiss: () -> Unit,
) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var mismatch by remember { mutableStateOf(false) }
    AppDialog(
        show = true,
        title = stringResource(R.string.backup_password_export_title),
        summary = stringResource(R.string.backup_password_export_summary),
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextField(
                value = password,
                onValueChange = { password = it; mismatch = false },
                label = stringResource(R.string.backup_password_label),
                useLabelAsPlaceholder = true,
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )
            TextField(
                value = confirm,
                onValueChange = { confirm = it; mismatch = false },
                label = stringResource(R.string.backup_password_confirm_label),
                useLabelAsPlaceholder = true,
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )
            if (mismatch) {
                Text(
                    text = stringResource(R.string.backup_password_mismatch),
                    style = AppTheme.textStyles.footnote1,
                    color = AppTheme.colorScheme.error,
                )
            }
AppDialogActions(listOf(
AppDialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                ),
AppDialogAction(
                    text = stringResource(R.string.done),
                    onClick = {
                        if (password == confirm && password.isNotBlank()) {
                            onConfirm(password.toCharArray())
                        } else {
                            mismatch = true
                        }
                    },
                    role = AppButtonRole.Primary,
                )
))
        }
    }
}

@Composable
internal fun ImportPasswordDialog(
    onConfirm: (CharArray) -> Unit,
    onDismiss: () -> Unit,
) {
    var password by remember { mutableStateOf("") }
    AppDialog(
        show = true,
        title = stringResource(R.string.backup_password_import_title),
        summary = stringResource(R.string.import_data_summary),
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextField(
                value = password,
                onValueChange = { password = it },
                label = stringResource(R.string.backup_password_label),
                useLabelAsPlaceholder = true,
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )
AppDialogActions(listOf(
AppDialogAction(
                    text = stringResource(R.string.cancel),
                    onClick = onDismiss,
                ),
AppDialogAction(
                    text = stringResource(R.string.done),
                    onClick = { onConfirm(password.toCharArray()) },
                    role = AppButtonRole.Primary,
                )
))
        }
    }
}

@Composable
internal fun ImportConfirmDialog(
    count: Int,
    onConfirm: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    AppDialog(
        show = true,
        title = stringResource(R.string.import_dialog_title),
        summary = stringResource(R.string.import_dialog_found, count),
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
AppDialogActions(listOf(
AppDialogAction(
                text = stringResource(R.string.import_notes_settings),
                onClick = { onConfirm(true) },
                role = AppButtonRole.Primary,
            ),
AppDialogAction(
                text = stringResource(R.string.import_notes_only),
                onClick = { onConfirm(false) },
            ),
AppDialogAction(
                text = stringResource(R.string.cancel),
                onClick = onDismiss,
            )
))
        }
    }
}

@Composable
internal fun BusyDialog(message: String) {
    AppDialog(
        show = true,
        onDismissRequest = {},
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                InfiniteProgressIndicator(
                    color = AppTheme.colorScheme.primary,
                    size = 36.dp,
                )
                Text(
                    text = message,
                    style = AppTheme.textStyles.body1,
                    textAlign = TextAlign.Center,
                )
            }
        },
    )
}