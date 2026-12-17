package io.github.sebaseliens.phonedoctor.feature.probes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.sebaseliens.phonedoctor.core.model.RepairCheckItem
import io.github.sebaseliens.phonedoctor.core.model.RepairCheckResult
import io.github.sebaseliens.phonedoctor.core.model.RepairOutcome
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import io.github.sebaseliens.phonedoctor.core.ui.partName

@Composable
fun RepairCheckScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RepairCheckViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val close = rememberQuitGuard(running = uiState.isRunning, onQuit = onBack)
    RepairCheckContent(
        uiState = uiState,
        onClose = close,
        onChoose = viewModel::choose,
        onRun = viewModel::run,
        onRestart = viewModel::restart,
        modifier = modifier,
    )
}

@Composable
internal fun RepairCheckContent(
    uiState: RepairCheckUiState,
    onClose: () -> Unit,
    onChoose: (ReplaceablePart) -> Unit,
    onRun: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CheckUpTopBar(
                title =
                    stringResource(
                        if (uiState is RepairCheckUiState.Result) {
                            R.string.repair_result_title
                        } else {
                            R.string.repair_title
                        },
                    ),
                onClose = onClose,
                icon = if (uiState is RepairCheckUiState.Choosing) R.drawable.ic_arrow_back else R.drawable.ic_close,
            )
        },
    ) { padding ->
        val inner =
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        when (uiState) {
            is RepairCheckUiState.Choosing -> Choosing(uiState, onChoose, onRun, inner)
            is RepairCheckUiState.Running -> Running(uiState, inner)
            is RepairCheckUiState.Result -> RepairResult(uiState.result, onRestart, onClose, inner)
        }
    }
}

@Composable
private fun Choosing(
    state: RepairCheckUiState.Choosing,
    onChoose: (ReplaceablePart) -> Unit,
    onRun: () -> Unit,
    modifier: Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.repair_which_part), style = MaterialTheme.typography.headlineSmall)
        Column(Modifier.selectableGroup()) {
            ReplaceablePart.entries.forEach { part ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = part == state.swapped,
                            onClick = { onChoose(part) },
                            role = Role.RadioButton,
                        ).padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = part == state.swapped, onClick = null)
                    Text(
                        partName(part),
                        modifier = Modifier.padding(start = 12.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
        Text(
            stringResource(R.string.repair_will_check),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        state.plan.forEachIndexed { index, part ->
            Column {
                Text(partName(part), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(if (index == 0) R.string.repair_role_swapped else R.string.repair_role_neighbour),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            stringResource(R.string.repair_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onRun, modifier = Modifier.fillMaxWidth()) {
            Text(pluralStringResource(R.plurals.repair_run, state.plan.size, state.plan.size))
        }
    }
}

@Composable
private fun Running(
    state: RepairCheckUiState.Running,
    modifier: Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            stringResource(R.string.repair_running_title, partName(state.swapped).lowercase()),
            style = MaterialTheme.typography.headlineSmall,
        )
        state.plan.forEachIndexed { index, part ->
            val (progress, status) =
                when {
                    index < state.current -> 1f to R.string.repair_status_done
                    index == state.current -> state.progress to R.string.repair_status_running
                    else -> 0f to R.string.repair_status_waiting
                }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(partName(part), style = MaterialTheme.typography.bodyLarge)
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                Text(stringResource(status), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun RepairResult(
    result: RepairCheckResult,
    onRestart: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.repair_result_eyebrow, partName(result.swapped)),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(result.conclusion, style = MaterialTheme.typography.bodyLarge)
                SampleDataNotice()
            }
        }
        result.items.forEach { RepairItemCard(it) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onDone) { Text(stringResource(R.string.repair_done)) }
            OutlinedButton(onClick = onRestart) { Text(stringResource(R.string.repair_check_another)) }
        }
    }
}

@Composable
private fun RepairItemCard(item: RepairCheckItem) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.measure, style = MaterialTheme.typography.titleMedium)
            Text(
                partName(item.part),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(
                    R.string.repair_before_after,
                    item.before ?: stringResource(R.string.repair_no_baseline),
                    item.after,
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
            OutcomeBadge(item.outcome)
        }
    }
}

@Composable
private fun OutcomeBadge(outcome: RepairOutcome) {
    val (label, color) =
        when (outcome) {
            RepairOutcome.FIXED -> {
                R.string.repair_outcome_fixed to MaterialTheme.colorScheme.primary
            }

            RepairOutcome.UNCHANGED -> {
                R.string.repair_outcome_unchanged to MaterialTheme.colorScheme.onSurfaceVariant
            }

            RepairOutcome.WORSE -> {
                R.string.repair_outcome_worse to MaterialTheme.colorScheme.error
            }

            RepairOutcome.NO_BASELINE_FAILS_SPEC -> {
                R.string.repair_outcome_no_baseline_fails to
                    MaterialTheme.colorScheme.error
            }

            RepairOutcome.NO_BASELINE_MEETS_SPEC -> {
                R.string.repair_outcome_no_baseline_meets to
                    MaterialTheme.colorScheme.primary
            }
        }
    BadgeChip(stringResource(label), color)
}

@Composable
private fun BadgeChip(
    label: String,
    color: Color,
) {
    SuggestionChip(
        onClick = {},
        label = { Text(label) },
        enabled = false,
        colors = SuggestionChipDefaults.suggestionChipColors(disabledLabelColor = color),
    )
}
