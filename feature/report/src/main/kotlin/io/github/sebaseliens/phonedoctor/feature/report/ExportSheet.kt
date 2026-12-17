package io.github.sebaseliens.phonedoctor.feature.report

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * Lets the user pick what to export. Nothing is written yet: confirming hands back to the report,
 * which says that export arrives with milestone M5.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExportSheet(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    var pdf by rememberSaveable { mutableStateOf(true) }
    var csv by rememberSaveable { mutableStateOf(false) }
    var json by rememberSaveable { mutableStateOf(false) }
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.export_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.export_intro), style = MaterialTheme.typography.bodyMedium)
            ExportOption(R.string.export_pdf, R.string.export_pdf_detail, pdf) { pdf = it }
            ExportOption(R.string.export_csv, R.string.export_csv_detail, csv) { csv = it }
            ExportOption(R.string.export_json, R.string.export_json_detail, json) { json = it }
            Text(stringResource(R.string.report_touch_never_exported), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.export_includes), style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = onConfirm,
                enabled = pdf || csv || json,
                modifier = Modifier.align(Alignment.End),
            ) { Text(stringResource(R.string.export_confirm)) }
        }
    }
}

@Composable
private fun ExportOption(
    @StringRes title: Int,
    @StringRes detail: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Column(Modifier.padding(start = 12.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(detail),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
