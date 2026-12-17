package io.github.sebaseliens.phonedoctor.feature.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.sebaseliens.phonedoctor.core.data.SampleScenario
import io.github.sebaseliens.phonedoctor.core.model.CheckUpKind
import io.github.sebaseliens.phonedoctor.core.model.PartHealth
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import io.github.sebaseliens.phonedoctor.core.ui.LikelihoodBar
import io.github.sebaseliens.phonedoctor.core.ui.LikelihoodChip
import io.github.sebaseliens.phonedoctor.core.ui.OnThisPhoneChip
import io.github.sebaseliens.phonedoctor.core.ui.partName
import io.github.sebaseliens.phonedoctor.core.ui.R as CoreUiR

/** The Health tab. */
@Composable
fun DashboardScreen(
    onOpenPart: (ReplaceablePart) -> Unit,
    onOpenReport: () -> Unit,
    onStartCheckUp: (CheckUpKind) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DashboardContent(
        uiState = uiState,
        onOpenPart = onOpenPart,
        onOpenReport = onOpenReport,
        onStartCheckUp = onStartCheckUp,
        onSelectScenario = viewModel::setScenario,
        modifier = modifier,
    )
}

private enum class HealthSheet { NONE, CERTAINTY, PRIVACY }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DashboardContent(
    uiState: DashboardUiState,
    onOpenPart: (ReplaceablePart) -> Unit,
    onOpenReport: () -> Unit,
    onStartCheckUp: (CheckUpKind) -> Unit,
    onSelectScenario: (SampleScenario) -> Unit,
    modifier: Modifier = Modifier,
) {
    var sheet by rememberSaveable { mutableStateOf(HealthSheet.NONE) }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.health_title))
                        Text(
                            stringResource(
                                R.string.health_subtitle,
                                uiState.deviceName,
                                stringResource(CoreUiR.string.sample_data_notice),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    OnThisPhoneChip(onClick = { sheet = HealthSheet.PRIVACY })
                    SampleDataMenu(uiState.scenario, onSelectScenario)
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (uiState.hasVerdicts) {
                item {
                    val lead = uiState.lead
                    if (lead != null) {
                        LeadCard(
                            lead = lead,
                            onOpen = { onOpenPart(lead.part) },
                            onHowSure = { sheet = HealthSheet.CERTAINTY },
                        )
                    } else {
                        NoLeadCard()
                    }
                }
                item { SectionTitle(stringResource(R.string.health_all_parts)) }
            } else {
                item { EmptyIntro() }
                item { SectionTitle(stringResource(R.string.health_empty_known)) }
            }
            items(uiState.parts, key = { it.part.name }) { part ->
                PartRow(
                    health = part,
                    onOpen = { onOpenPart(part.part) },
                    onStartCheckUp = onStartCheckUp,
                    onHowSure = { sheet = HealthSheet.CERTAINTY },
                )
            }
            item {
                if (uiState.hasVerdicts) {
                    RepairCard(onRepairCheck = { onStartCheckUp(CheckUpKind.REPAIR_CHECK) })
                } else {
                    BaselineTip()
                }
            }
            item {
                OutlinedButton(onClick = onOpenReport, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.health_report_button))
                }
            }
            item {
                Text(
                    stringResource(R.string.health_footer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    when (sheet) {
        HealthSheet.CERTAINTY -> CertaintySheet(onDismiss = { sheet = HealthSheet.NONE })
        HealthSheet.PRIVACY -> PrivacySheet(onDismiss = { sheet = HealthSheet.NONE })
        HealthSheet.NONE -> Unit
    }
}

@Composable
private fun SampleDataMenu(
    scenario: SampleScenario,
    onSelectScenario: (SampleScenario) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    IconButton(onClick = { expanded = true }) {
        Icon(painterResource(R.drawable.ic_more_vert), contentDescription = stringResource(R.string.health_more))
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        Text(
            stringResource(R.string.health_menu_sample_header),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SampleScenario.entries.forEach { option ->
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(
                            when (option) {
                                SampleScenario.FIRST_LAUNCH -> R.string.health_menu_first_launch
                                SampleScenario.AFTER_THREE_WEEKS -> R.string.health_menu_after_three_weeks
                            },
                        ),
                    )
                },
                leadingIcon = { RadioButton(selected = option == scenario, onClick = null) },
                onClick = {
                    expanded = false
                    onSelectScenario(option)
                },
            )
        }
    }
}

@Composable
private fun LeadCard(
    lead: PartHealth.Assessed,
    onOpen: () -> Unit,
    onHowSure: () -> Unit,
) {
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.health_lead_label), style = MaterialTheme.typography.labelLarge)
            Text(partName(lead.part), style = MaterialTheme.typography.headlineSmall)
            LikelihoodChip(lead.faultLikelihood, onClick = onHowSure)
            LikelihoodBar(lead.faultLikelihood)
            Text(lead.summary, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpen) { Text(stringResource(R.string.health_lead_evidence)) }
                TextButton(onClick = onHowSure) { Text(stringResource(R.string.health_lead_how_sure)) }
            }
        }
    }
}

@Composable
private fun NoLeadCard() {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.health_no_lead_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.health_no_lead_body), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun EmptyIntro() {
    Column(Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.health_empty_title), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.health_empty_lead), style = MaterialTheme.typography.bodyLarge)
        Text(
            stringResource(R.string.health_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
}

@Composable
private fun PartRow(
    health: PartHealth,
    onOpen: () -> Unit,
    onStartCheckUp: (CheckUpKind) -> Unit,
    onHowSure: () -> Unit,
) {
    OutlinedCard(Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    partName(health.part),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                when (health) {
                    is PartHealth.Assessed -> {
                        LikelihoodChip(health.faultLikelihood, onClick = onHowSure)
                    }

                    is PartHealth.NotChecked -> {
                        health.suggestedCheckUp?.let { kind ->
                            FilledTonalButton(onClick = { onStartCheckUp(kind) }) {
                                Text(stringResource(R.string.health_check))
                            }
                        }
                    }
                }
            }
            when (health) {
                is PartHealth.Assessed -> {
                    LikelihoodBar(health.faultLikelihood)
                    Text(
                        health.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                is PartHealth.NotChecked -> {
                    Text(
                        notCheckedLine(health),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun notCheckedLine(health: PartHealth.NotChecked): String {
    val kind = health.suggestedCheckUp
    return when {
        kind != null -> stringResource(R.string.health_not_checked_with, checkUpName(kind))
        health.part.learnsFromCharging -> stringResource(R.string.health_learns_from_charging)
        else -> stringResource(R.string.health_no_test)
    }
}

/** Parts the charging log informs without any check-up. */
internal val ReplaceablePart.learnsFromCharging: Boolean
    get() = this == ReplaceablePart.BATTERY || this == ReplaceablePart.USB_C_AND_LOUDSPEAKER

@Composable
internal fun checkUpName(kind: CheckUpKind): String =
    stringResource(
        when (kind) {
            CheckUpKind.TOUCH_SCREEN -> R.string.checkup_touch_screen
            CheckUpKind.CAMERAS -> R.string.checkup_cameras
            CheckUpKind.REPAIR_CHECK -> R.string.checkup_repair
        },
    )

@Composable
private fun RepairCard(onRepairCheck: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(top = 12.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.health_repair_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.health_repair_body), style = MaterialTheme.typography.bodyMedium)
            FilledTonalButton(onClick = onRepairCheck) { Text(stringResource(R.string.health_repair_button)) }
        }
    }
}

@Composable
private fun BaselineTip() {
    Card(Modifier.fillMaxWidth().padding(top = 12.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.health_tip_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.health_tip_body), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
