package io.github.sebaseliens.phonedoctor.feature.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.sebaseliens.phonedoctor.core.model.PartHealth
import io.github.sebaseliens.phonedoctor.core.model.PartLinks
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import io.github.sebaseliens.phonedoctor.core.ui.LikelihoodBar
import io.github.sebaseliens.phonedoctor.core.ui.LikelihoodChip
import io.github.sebaseliens.phonedoctor.core.ui.partName
import kotlinx.coroutines.launch
import io.github.sebaseliens.phonedoctor.core.ui.R as CoreUiR

/** The parts report: ranked verdicts with their evidence and links, and an export action. */
@Composable
fun ReportScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReportViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ReportContent(uiState = uiState, onBack = onBack, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReportContent(
    uiState: ReportUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showExport by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val notYet = stringResource(R.string.export_not_yet)
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.report_title))
                        Text(
                            stringResource(
                                R.string.report_subtitle,
                                uiState.deviceName,
                                stringResource(CoreUiR.string.sample_data_notice),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.report_back),
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { showExport = true }) { Text(stringResource(R.string.report_export)) }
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
            if (uiState.isEmpty) {
                item { EmptyReport() }
            } else {
                item { Text(stringResource(R.string.report_intro), style = MaterialTheme.typography.bodyMedium) }
                itemsIndexed(uiState.ranked, key = { _, item -> item.health.part.name }) { index, ranked ->
                    RankedPartCard(rank = index + 1, ranked = ranked)
                }
            }
            if (uiState.notRanked.isNotEmpty()) {
                item { NotRanked(uiState.notRanked) }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FootNote(stringResource(R.string.report_links_note))
                    FootNote(stringResource(R.string.report_touch_never_exported))
                }
            }
        }
    }
    if (showExport) {
        ExportSheet(
            onDismiss = { showExport = false },
            onConfirm = {
                showExport = false
                scope.launch { snackbarHostState.showSnackbar(notYet) }
            },
        )
    }
}

@Composable
private fun EmptyReport() {
    Column(Modifier.padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.report_empty_title), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.report_empty_body), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun RankedPartCard(
    rank: Int,
    ranked: RankedPart,
) {
    val health = ranked.health
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.report_rank, rank, partName(health.part)),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                LikelihoodChip(health.faultLikelihood)
            }
            LikelihoodBar(health.faultLikelihood)
            Text(health.summary, style = MaterialTheme.typography.bodyMedium)
            health.evidence.forEach { evidence ->
                Row {
                    Text("•", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(16.dp))
                    Text(evidence.finding, style = MaterialTheme.typography.bodySmall)
                }
            }
            ranked.links?.let { PartLinkButtons(it) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PartLinkButtons(links: PartLinks) {
    val uriHandler = LocalUriHandler.current
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { uriHandler.openUri(links.sparePartUrl) }) {
            Text(stringResource(R.string.report_spare_part))
        }
        OutlinedButton(onClick = { uriHandler.openUri(links.repairGuideUrl) }) {
            Text(stringResource(R.string.report_repair_guide))
        }
    }
}

@Composable
private fun NotRanked(parts: List<PartHealth.NotChecked>) {
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.report_not_ranked), style = MaterialTheme.typography.titleSmall)
        parts.forEach { part ->
            val line =
                when {
                    part.suggestedCheckUp != null -> {
                        R.string.report_not_ranked_check_up
                    }

                    part.part == ReplaceablePart.BATTERY || part.part == ReplaceablePart.USB_C_AND_LOUDSPEAKER -> {
                        R.string.report_not_ranked_charging
                    }

                    else -> {
                        R.string.report_not_ranked_no_test
                    }
                }
            Text(
                stringResource(line, partName(part.part)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FootNote(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
