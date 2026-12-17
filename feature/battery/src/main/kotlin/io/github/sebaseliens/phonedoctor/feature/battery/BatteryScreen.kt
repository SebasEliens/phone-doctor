package io.github.sebaseliens.phonedoctor.feature.battery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.sebaseliens.phonedoctor.core.ui.OnThisPhoneChip
import io.github.sebaseliens.phonedoctor.core.ui.R as CoreUiR

/** Stateful entry point the app shell calls: wires the ViewModel to [BatteryContent]. */
@Composable
fun BatteryScreen(
    modifier: Modifier = Modifier,
    viewModel: BatteryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BatteryContent(
        uiState = uiState,
        onAnswerChargeLimit = viewModel::answerChargeLimit,
        onOpenSession = viewModel::openSession,
        onCloseSession = viewModel::closeSession,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatteryContent(
    uiState: BatteryUiState,
    onAnswerChargeLimit: (Boolean) -> Unit,
    onOpenSession: (Long) -> Unit,
    onCloseSession: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPrivacy by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { BatteryTitle(uiState) },
                actions = {
                    OnThisPhoneChip(
                        onClick = { showPrivacy = true },
                        modifier = Modifier.padding(end = 8.dp),
                    )
                },
            )
        },
    ) { padding ->
        when (uiState) {
            is BatteryUiState.Learning -> {
                LearningContent(uiState, Modifier.padding(padding))
            }

            is BatteryUiState.Logged -> {
                LoggedContent(uiState, onAnswerChargeLimit, onOpenSession, Modifier.padding(padding))
            }
        }
    }
    if (uiState is BatteryUiState.Logged) {
        uiState.openSession?.let { ChargeSessionSheet(it, onDismiss = onCloseSession) }
    }
    if (showPrivacy) {
        ModalBottomSheet(onDismissRequest = { showPrivacy = false }) {
            Text(
                stringResource(R.string.battery_privacy),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
            )
        }
    }
}

@Composable
private fun BatteryTitle(uiState: BatteryUiState) {
    Column {
        Text(stringResource(R.string.battery_title))
        val subtitle =
            when (uiState) {
                is BatteryUiState.Learning -> {
                    stringResource(R.string.battery_logging_since_today)
                }

                is BatteryUiState.Logged -> {
                    stringResource(
                        R.string.battery_subtitle,
                        pluralStringResource(
                            R.plurals.battery_charges_logged,
                            uiState.sessions.size,
                            uiState.sessions.size,
                        ),
                        pluralStringResource(R.plurals.battery_in_days, uiState.daysLogged, uiState.daysLogged),
                    )
                }
            }
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Marks the whole screen as sample data, once and quietly. */
@Composable
private fun SampleDataNotice() {
    Text(
        stringResource(CoreUiR.string.sample_data_notice),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.outline,
    )
}

@Composable
private fun LoggedContent(
    uiState: BatteryUiState.Logged,
    onAnswerChargeLimit: (Boolean) -> Unit,
    onOpenSession: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SampleDataNotice() }
        item { CapacityCard(uiState.capacity) }
        uiState.chargeLimit?.let { limit ->
            item { ChargeLimitCard(limit, onAnswerChargeLimit) }
        }
        if (uiState.sessions.isNotEmpty()) {
            item {
                Text(
                    stringResource(R.string.battery_sessions_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            items(uiState.sessions, key = { it.id }) { session ->
                ChargeSessionRow(session, onClick = { onOpenSession(session.id) })
            }
        }
    }
}

@Composable
private fun LearningContent(
    uiState: BatteryUiState.Learning,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SampleDataNotice()
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.battery_empty_title), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.padding(top = 4.dp))
                Text(
                    stringResource(R.string.battery_empty_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        stringResource(R.string.battery_empty_progress_label),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        stringResource(
                            R.string.battery_empty_progress,
                            uiState.chargesLogged,
                            uiState.chargesForFirstEstimate,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                LinearProgressIndicator(
                    progress = { uiState.chargesLogged.toFloat() / uiState.chargesForFirstEstimate },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    pluralStringResource(
                        R.plurals.battery_empty_first_estimate,
                        uiState.chargesForFirstEstimate,
                        uiState.chargesForFirstEstimate,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
