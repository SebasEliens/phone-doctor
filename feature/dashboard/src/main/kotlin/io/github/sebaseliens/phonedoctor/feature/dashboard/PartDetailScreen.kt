package io.github.sebaseliens.phonedoctor.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.sebaseliens.phonedoctor.core.model.CheckUpKind
import io.github.sebaseliens.phonedoctor.core.model.Evidence
import io.github.sebaseliens.phonedoctor.core.model.EvidenceSource
import io.github.sebaseliens.phonedoctor.core.model.PartHealth
import io.github.sebaseliens.phonedoctor.core.model.PartLinks
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import io.github.sebaseliens.phonedoctor.core.model.TouchCheckResult
import io.github.sebaseliens.phonedoctor.core.ui.LikelihoodBar
import io.github.sebaseliens.phonedoctor.core.ui.LikelihoodChip
import io.github.sebaseliens.phonedoctor.core.ui.partName
import kotlin.math.roundToInt

private const val PERCENT = 100
private const val MAP_WIDTH_FRACTION = 0.6f

/** The evidence, limits and next steps for one part. */
@Composable
fun PartDetailScreen(
    part: ReplaceablePart,
    onBack: () -> Unit,
    onOpenReport: () -> Unit,
    onStartCheckUp: (CheckUpKind) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PartDetailViewModel =
        hiltViewModel<PartDetailViewModel, PartDetailViewModel.Factory>(
            key = part.name,
            creationCallback = { factory -> factory.create(part) },
        ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PartDetailContent(
        uiState = uiState,
        onBack = onBack,
        onOpenReport = onOpenReport,
        onStartCheckUp = onStartCheckUp,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PartDetailContent(
    uiState: PartDetailUiState,
    onBack: () -> Unit,
    onOpenReport: () -> Unit,
    onStartCheckUp: (CheckUpKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCertainty by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(partName(uiState.health.part)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.detail_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (val health = uiState.health) {
                is PartHealth.Assessed -> {
                    AssessedDetail(
                        health = health,
                        touchMap = uiState.touchMap,
                        onHowSure = { showCertainty = true },
                        onRepairCheck = { onStartCheckUp(CheckUpKind.REPAIR_CHECK) },
                    )
                }

                is PartHealth.NotChecked -> {
                    NotCheckedDetail(health, onStartCheckUp)
                }
            }
            uiState.links?.let { PartLinkButtons(it) }
            OutlinedButton(onClick = onOpenReport, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.detail_report))
            }
            Text(
                stringResource(R.string.detail_links_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    if (showCertainty) CertaintySheet(onDismiss = { showCertainty = false })
}

@Composable
private fun AssessedDetail(
    health: PartHealth.Assessed,
    touchMap: TouchCheckResult?,
    onHowSure: () -> Unit,
    onRepairCheck: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LikelihoodChip(health.faultLikelihood, onClick = onHowSure)
        LikelihoodBar(health.faultLikelihood)
        Row {
            ScaleLabel(stringResource(R.string.detail_scale_start), Modifier.weight(1f))
            ScaleLabel(stringResource(R.string.detail_scale_end))
        }
        Text(health.summary, style = MaterialTheme.typography.bodyLarge)
    }
    Section(stringResource(R.string.detail_why)) {
        health.evidence.forEach { EvidenceItem(it) }
    }
    touchMap?.let { TouchMapCard(it) }
    if (health.cannotTell.isNotEmpty()) {
        Section(stringResource(R.string.detail_cannot_tell)) {
            health.cannotTell.forEach { Bullet(it) }
        }
    }
    if (health.nextSteps.isNotEmpty()) {
        Section(stringResource(R.string.detail_next_steps)) {
            health.nextSteps.forEachIndexed { index, step -> Bullet(step, marker = "${index + 1}.") }
            FilledTonalButton(onClick = onRepairCheck) { Text(stringResource(R.string.detail_repair_check)) }
        }
    }
}

@Composable
private fun ScaleLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun NotCheckedDetail(
    health: PartHealth.NotChecked,
    onStartCheckUp: (CheckUpKind) -> Unit,
) {
    Section(stringResource(R.string.detail_not_checked_title)) {
        val kind = health.suggestedCheckUp
        val why =
            when {
                kind != null -> stringResource(R.string.detail_not_checked_check_up, checkUpName(kind))
                health.part.learnsFromCharging -> stringResource(R.string.detail_not_checked_charging)
                else -> stringResource(R.string.detail_not_checked_no_test)
            }
        Text(why, style = MaterialTheme.typography.bodyLarge)
        kind?.let {
            Button(onClick = { onStartCheckUp(it) }) { Text(stringResource(R.string.detail_start_check_up)) }
        }
    }
}

@Composable
private fun Section(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@Composable
private fun EvidenceItem(evidence: Evidence) {
    Column {
        Text(evidence.finding, style = MaterialTheme.typography.bodyMedium)
        Text(
            stringResource(R.string.detail_evidence_source, evidence.signal, sourceName(evidence.source)),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun sourceName(source: EvidenceSource): String =
    stringResource(
        when (source) {
            EvidenceSource.PASSIVE_LOG -> R.string.detail_source_passive
            EvidenceSource.CHECK_UP -> R.string.detail_source_check_up
            EvidenceSource.USER_ANSWER -> R.string.detail_source_user
        },
    )

@Composable
private fun Bullet(
    text: String,
    marker: String = "•",
) {
    Row {
        Text(marker, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(20.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun TouchMapCard(result: TouchCheckResult) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(R.string.detail_map_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth(),
            )
            TouchSensorMap(result, Modifier.fillMaxWidth(MAP_WIDTH_FRACTION))
            Text(
                pluralStringResource(
                    R.plurals.detail_map_caption,
                    result.ghosts.size,
                    result.ghosts.size,
                    (result.shareOnBands * PERCENT).roundToInt(),
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                stringResource(R.string.detail_map_sample),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PartLinkButtons(links: PartLinks) {
    val uriHandler = LocalUriHandler.current
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { uriHandler.openUri(links.sparePartUrl) }) {
            Text(stringResource(R.string.detail_spare_part))
        }
        OutlinedButton(onClick = { uriHandler.openUri(links.repairGuideUrl) }) {
            Text(stringResource(R.string.detail_repair_guide))
        }
    }
}
