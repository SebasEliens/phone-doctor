package io.github.sebaseliens.phonedoctor.feature.probes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.sebaseliens.phonedoctor.core.model.GhostTouch
import io.github.sebaseliens.phonedoctor.core.model.HandlingStep
import io.github.sebaseliens.phonedoctor.core.model.Likelihood
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import io.github.sebaseliens.phonedoctor.core.model.StepResult
import io.github.sebaseliens.phonedoctor.core.model.TouchCheckResult
import io.github.sebaseliens.phonedoctor.core.ui.LikelihoodBar
import io.github.sebaseliens.phonedoctor.core.ui.LikelihoodChip
import io.github.sebaseliens.phonedoctor.core.ui.likelihoodWord
import io.github.sebaseliens.phonedoctor.core.ui.partName
import kotlin.math.floor
import kotlin.math.roundToInt

@Composable
fun TouchCheckScreen(
    onBack: () -> Unit,
    onOpenReport: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TouchCheckViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val close = rememberQuitGuard(running = uiState.isRunning, onQuit = onBack)
    TouchCheckContent(
        uiState = uiState,
        actions =
            TouchCheckActions(
                onClose = close,
                onStart = viewModel::start,
                onTap = viewModel::onCalibrationTap,
                onSkipStep = viewModel::skipStep,
                onDragCell = viewModel::onDragCell,
                onDragDone = viewModel::finishDrag,
                onSaveBaseline = viewModel::saveAsBaseline,
                onOpenReport = onOpenReport,
            ),
        modifier = modifier,
    )
}

@Composable
internal fun TouchCheckContent(
    uiState: TouchCheckUiState,
    actions: TouchCheckActions,
    modifier: Modifier = Modifier,
) {
    if (uiState.isRunning) {
        DarkCheckUpTheme { TouchCheckScaffold(uiState, actions, modifier) }
    } else {
        TouchCheckScaffold(uiState, actions, modifier)
    }
}

@Composable
private fun TouchCheckScaffold(
    uiState: TouchCheckUiState,
    actions: TouchCheckActions,
    modifier: Modifier,
) {
    val snackbar = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.touch_result_baseline_saved)
    val saved = (uiState as? TouchCheckUiState.Result)?.baselineSaved == true
    LaunchedEffect(saved) { if (saved) snackbar.showSnackbar(savedMessage) }

    val title =
        when (uiState) {
            is TouchCheckUiState.Result -> {
                stringResource(R.string.touch_result_title)
            }

            is TouchCheckUiState.Calibrating -> {
                stringResource(R.string.touch_title) + " · " + stringResource(R.string.touch_getting_ready)
            }

            is TouchCheckUiState.Handling -> {
                stringResource(R.string.checkup_step_of, TimedSteps.indexOf(uiState.step) + 1, TOUCH_STEP_COUNT)
            }

            is TouchCheckUiState.FingerDrag -> {
                stringResource(R.string.checkup_step_of, TOUCH_STEP_COUNT, TOUCH_STEP_COUNT)
            }

            TouchCheckUiState.Intro -> {
                stringResource(R.string.touch_title)
            }
        }
    Scaffold(
        modifier = modifier,
        topBar = {
            CheckUpTopBar(
                title = title,
                onClose = actions.onClose,
                icon = if (uiState == TouchCheckUiState.Intro) R.drawable.ic_arrow_back else R.drawable.ic_close,
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val inner = Modifier.padding(padding).fillMaxSize()
        when (uiState) {
            TouchCheckUiState.Intro -> TouchIntro(actions.onStart, inner)
            is TouchCheckUiState.Calibrating -> Calibration(uiState, actions.onTap, inner)
            is TouchCheckUiState.Handling -> HandlingStepContent(uiState, actions.onSkipStep, inner)
            is TouchCheckUiState.FingerDrag -> FingerDragContent(uiState, actions.onDragCell, actions.onDragDone, inner)
            is TouchCheckUiState.Result -> TouchResult(uiState.result, actions, inner)
        }
    }
}

@Composable
private fun TouchIntro(
    onStart: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.touch_intro_headline), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.touch_intro_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        (TimedSteps + HandlingStep.FINGER_DRAG).forEachIndexed { index, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${index + 1}", fontWeight = FontWeight.Bold)
                Text(stringResource(step.instructionRes()), style = MaterialTheme.typography.bodyLarge)
            }
        }
        OutlinedCard {
            Text(
                stringResource(R.string.touch_intro_privacy),
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.checkup_start)) }
    }
}

@Composable
private fun Calibration(
    state: TouchCheckUiState.Calibrating,
    onTap: () -> Unit,
    modifier: Modifier,
) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StepSegments(count = TOUCH_STEP_COUNT + 1, current = 0)
        Text(stringResource(R.string.touch_calibrate_instruction), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.touch_calibrate_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            Button(onClick = onTap, modifier = Modifier.size(120.dp), shape = CircleShape) {
                Text(
                    stringResource(R.string.touch_calibrate_count, state.taps, CALIBRATION_TAPS),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}

@Composable
private fun HandlingStepContent(
    state: TouchCheckUiState.Handling,
    onSkipStep: () -> Unit,
    modifier: Modifier,
) {
    val index = TimedSteps.indexOf(state.step)
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StepSegments(count = TOUCH_STEP_COUNT + 1, current = index + 1)
        Text(
            "${index + 1}. " + stringResource(state.step.instructionRes()),
            style = MaterialTheme.typography.headlineSmall,
        )
        state.step.hintRes()?.let {
            Text(
                stringResource(it),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SensorMap(
                panelWidth = state.panelWidth,
                panelHeight = state.panelHeight,
                ghosts = state.ghosts,
                rowBand = null,
                columnBand = null,
                modifier = Modifier.width(92.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.touch_ghosts_this_step), style = MaterialTheme.typography.labelMedium)
                Text("${state.ghosts.size}", style = MaterialTheme.typography.displayMedium)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.touch_ghosts_total), style = MaterialTheme.typography.labelMedium)
                Text("${state.totalGhosts}", style = MaterialTheme.typography.headlineSmall)
                val live = state.step.liveHintRes()
                if (live != null && state.ghosts.size > LIVE_HINT_AFTER) {
                    Text(
                        stringResource(live),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(progress = { 1f - state.progress }, modifier = Modifier.size(64.dp))
                Text(stringResource(R.string.touch_step_seconds, state.secondsLeft))
            }
            OutlinedButton(onClick = onSkipStep) { Text(stringResource(R.string.touch_next_step)) }
        }
    }
}

@Composable
private fun FingerDragContent(
    state: TouchCheckUiState.FingerDrag,
    onDragCell: (Int) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier,
) {
    val report by rememberUpdatedState(onDragCell)
    val paint = MaterialTheme.colorScheme.primary
    Box(modifier) {
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    fun cellAt(position: Offset): Int? = dragCell(position, size)
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        cellAt(down.position)?.let(report)
                        do {
                            val event = awaitPointerEvent()
                            event.changes.forEach { change ->
                                cellAt(change.position)?.let(report)
                                change.consume()
                            }
                        } while (event.changes.any { it.pressed })
                    }
                },
        ) {
            val cell = Size(size.width / DRAG_COLUMNS, size.height / DRAG_ROWS)
            state.covered.forEach { index ->
                drawRect(
                    paint.copy(alpha = PAINT_ALPHA),
                    topLeft = Offset(index % DRAG_COLUMNS * cell.width, index / DRAG_COLUMNS * cell.height),
                    size = cell,
                )
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface.copy(alpha = OVERLAY_ALPHA))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StepSegments(count = TOUCH_STEP_COUNT + 1, current = TOUCH_STEP_COUNT)
            Text(
                "$TOUCH_STEP_COUNT. " + stringResource(R.string.touch_step_finger_drag),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                stringResource(
                    R.string.touch_drag_coverage,
                    (state.coverage * PERCENT).roundToInt(),
                    state.secondsLeft,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Button(onClick = onDone, modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp)) {
            Text(stringResource(R.string.touch_drag_done))
        }
    }
}

/** The drag-grid cell under [position], or null if it lies outside the area. */
internal fun dragCell(
    position: Offset,
    size: IntSize,
): Int? {
    if (size.width == 0 || size.height == 0) return null
    val column = floor(position.x / size.width * DRAG_COLUMNS).toInt()
    val row = floor(position.y / size.height * DRAG_ROWS).toInt()
    val inside = column in 0 until DRAG_COLUMNS && row in 0 until DRAG_ROWS
    return if (inside) row * DRAG_COLUMNS + column else null
}

@Composable
private fun TouchResult(
    result: TouchCheckResult,
    actions: TouchCheckActions,
    modifier: Modifier,
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    pluralStringResource(R.plurals.touch_result_found, result.ghosts.size, result.ghosts.size),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    stringResource(
                        R.string.checkup_verdict,
                        partName(ReplaceablePart.DISPLAY),
                        likelihoodWord(result.verdict),
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                )
                LikelihoodBar(result.verdict)
                LikelihoodChip(result.verdict)
                Text(stringResource(R.string.touch_result_explanation), style = MaterialTheme.typography.bodyMedium)
                SampleDataNotice()
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.touch_result_where), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SensorMap(
                        panelWidth = result.panelWidth,
                        panelHeight = result.panelHeight,
                        ghosts = result.ghosts,
                        rowBand = result.rowBand,
                        columnBand = result.columnBand,
                        modifier = Modifier.width(112.dp),
                    )
                    Text(
                        if (result.rowBand != null || result.columnBand != null) {
                            stringResource(R.string.touch_result_bands, (result.shareOnBands * PERCENT).roundToInt())
                        } else {
                            stringResource(R.string.touch_result_no_bands)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.touch_result_when), style = MaterialTheme.typography.titleMedium)
                val most = result.steps.maxOfOrNull { it.perMinute }?.takeIf { it > 0 } ?: 1.0
                result.steps.forEach { RateRow(it, most) }
                Text(
                    stringResource(R.string.touch_result_drag_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.touch_result_next), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.touch_result_next_body), style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = actions.onOpenReport) { Text(stringResource(R.string.touch_result_open_report)) }
                    TextButton(
                        onClick = actions.onSaveBaseline,
                    ) { Text(stringResource(R.string.touch_result_save_baseline)) }
                }
            }
        }
    }
}

@Composable
private fun RateRow(
    step: StepResult,
    most: Double,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(step.step.rateNameRes()),
            modifier = Modifier.width(88.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
        LinearProgressIndicator(
            progress = { (step.perMinute / most).toFloat() },
            modifier = Modifier.weight(1f),
            color = if (step.ghostTouches == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            drawStopIndicator = {},
        )
        Text(
            stringResource(R.string.touch_result_rate, step.perMinute.roundToInt()),
            modifier = Modifier.width(56.dp),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/** The touch panel to scale, with ghost touches as dots and the suspect sensor row and column shaded. */
@Composable
private fun SensorMap(
    panelWidth: Int,
    panelHeight: Int,
    ghosts: List<GhostTouch>,
    rowBand: IntRange?,
    columnBand: IntRange?,
    modifier: Modifier = Modifier,
) {
    val outline = MaterialTheme.colorScheme.outline
    val band = MaterialTheme.colorScheme.error.copy(alpha = BAND_ALPHA)
    val dot = MaterialTheme.colorScheme.error
    val description = stringResource(R.string.touch_result_map_description, ghosts.size)
    Canvas(
        modifier
            .aspectRatio(panelWidth.toFloat() / panelHeight)
            .semantics { contentDescription = description },
    ) {
        val sx = size.width / panelWidth
        val sy = size.height / panelHeight
        rowBand?.let { drawRect(band, Offset(0f, it.first * sy), Size(size.width, bandSpan(it, MIN_BAND_PX) * sy)) }
        columnBand?.let { drawRect(band, Offset(it.first * sx, 0f), Size(bandSpan(it, MIN_BAND_PX) * sx, size.height)) }
        ghosts.forEach { drawCircle(dot, radius = DOT_RADIUS.dp.toPx(), center = Offset(it.x * sx, it.y * sy)) }
        drawPanelOutline(outline)
    }
}

private fun bandSpan(
    range: IntRange,
    minimum: Int,
): Float = maxOf(range.last - range.first, minimum).toFloat()

private fun DrawScope.drawPanelOutline(color: Color) {
    drawRoundRect(
        color,
        cornerRadius = CornerRadius(PANEL_CORNER.dp.toPx()),
        style = Stroke(width = 2.dp.toPx()),
    )
}

private fun HandlingStep.instructionRes(): Int =
    when (this) {
        HandlingStep.FLAT -> R.string.touch_step_flat
        HandlingStep.HELD -> R.string.touch_step_held
        HandlingStep.FLEXED -> R.string.touch_step_flexed
        HandlingStep.PLUGGED_IN -> R.string.touch_step_plugged_in
        HandlingStep.FINGER_DRAG -> R.string.touch_step_finger_drag
    }

private fun HandlingStep.hintRes(): Int? =
    when (this) {
        HandlingStep.FLAT -> R.string.touch_step_flat_hint
        HandlingStep.HELD -> R.string.touch_step_held_hint
        HandlingStep.FLEXED -> R.string.touch_step_flexed_hint
        HandlingStep.PLUGGED_IN -> R.string.touch_step_plugged_in_hint
        HandlingStep.FINGER_DRAG -> null
    }

private fun HandlingStep.liveHintRes(): Int? =
    when (this) {
        HandlingStep.HELD -> R.string.touch_step_held_live
        HandlingStep.FLEXED -> R.string.touch_step_flexed_live
        HandlingStep.PLUGGED_IN -> R.string.touch_step_plugged_in_live
        HandlingStep.FLAT, HandlingStep.FINGER_DRAG -> null
    }

private fun HandlingStep.rateNameRes(): Int =
    when (this) {
        HandlingStep.FLAT -> R.string.touch_rate_flat
        HandlingStep.HELD -> R.string.touch_rate_held
        HandlingStep.FLEXED -> R.string.touch_rate_flexed
        HandlingStep.PLUGGED_IN -> R.string.touch_rate_plugged_in
        HandlingStep.FINGER_DRAG -> R.string.touch_rate_finger_drag
    }

private const val LIVE_HINT_AFTER = 3
private const val PERCENT = 100
private const val PAINT_ALPHA = 0.5f
private const val OVERLAY_ALPHA = 0.85f
private const val BAND_ALPHA = 0.3f
private const val DOT_RADIUS = 2.5f
private const val PANEL_CORNER = 10
private const val MIN_BAND_PX = 40
