package io.github.sebaseliens.phonedoctor.feature.probes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.sebaseliens.phonedoctor.core.model.CameraCheckResult
import io.github.sebaseliens.phonedoctor.core.model.CameraId
import io.github.sebaseliens.phonedoctor.core.model.CameraShot
import io.github.sebaseliens.phonedoctor.core.model.Likelihood
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import io.github.sebaseliens.phonedoctor.core.ui.LikelihoodBar
import io.github.sebaseliens.phonedoctor.core.ui.LikelihoodChip
import io.github.sebaseliens.phonedoctor.core.ui.likelihoodWord
import io.github.sebaseliens.phonedoctor.core.ui.partName
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CameraCheckScreen(
    onBack: () -> Unit,
    onStartRepairCheck: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CameraCheckViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val close = rememberQuitGuard(running = uiState.isRunning, onQuit = onBack)
    CameraCheckContent(
        uiState = uiState,
        onClose = close,
        onStart = viewModel::start,
        onCapture = viewModel::capture,
        onStartRepairCheck = onStartRepairCheck,
        modifier = modifier,
    )
}

@Composable
internal fun CameraCheckContent(
    uiState: CameraCheckUiState,
    onClose: () -> Unit,
    onStart: () -> Unit,
    onCapture: () -> Unit,
    onStartRepairCheck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val body: @Composable () -> Unit = {
        Scaffold(
            modifier = modifier,
            topBar = {
                CheckUpTopBar(
                    title =
                        when (uiState) {
                            CameraCheckUiState.Intro -> {
                                stringResource(R.string.camera_title)
                            }

                            is CameraCheckUiState.Capturing -> {
                                stringResource(
                                    R.string.checkup_step_of,
                                    uiState.step.ordinal + 1,
                                    CameraStep.entries.size,
                                )
                            }

                            is CameraCheckUiState.Result -> {
                                stringResource(R.string.camera_result_title)
                            }
                        },
                    onClose = onClose,
                    icon = if (uiState == CameraCheckUiState.Intro) R.drawable.ic_arrow_back else R.drawable.ic_close,
                )
            },
        ) { padding ->
            val inner = Modifier.padding(padding).fillMaxSize()
            when (uiState) {
                CameraCheckUiState.Intro -> CameraIntro(onStart, inner)
                is CameraCheckUiState.Capturing -> Capturing(uiState, onCapture, inner)
                is CameraCheckUiState.Result -> CameraResult(uiState.result, onStart, onStartRepairCheck, inner)
            }
        }
    }
    if (uiState.isRunning) DarkCheckUpTheme(body) else body()
}

@Composable
private fun CameraIntro(
    onStart: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.camera_intro_headline), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.camera_intro_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Card(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Target(Modifier.width(56.dp), color = MaterialTheme.colorScheme.onSurface)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        stringResource(R.string.camera_intro_target_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(stringResource(R.string.camera_intro_target_body), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        CameraStep.entries.forEachIndexed { index, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${index + 1}", fontWeight = FontWeight.Bold)
                Text(stringResource(step.labelRes()), style = MaterialTheme.typography.bodyLarge)
            }
        }
        Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.checkup_start)) }
    }
}

@Composable
private fun Capturing(
    state: CameraCheckUiState.Capturing,
    onCapture: () -> Unit,
    modifier: Modifier,
) {
    val dark = state.step == CameraStep.DARK_FRAME
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StepSegments(count = CameraStep.entries.size, current = state.step.ordinal)
        Text(stringResource(state.step.instructionRes()), style = MaterialTheme.typography.titleLarge)
        Viewfinder(state.step, hotPixels = state.hotPixels ?: 0)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(if (dark) R.string.camera_hot_pixels else R.string.camera_focus))
            Text(
                when {
                    state.hotPixels != null -> stringResource(R.string.camera_hot_pixels_found, state.hotPixels)
                    state.shot != null -> stringResource(R.string.camera_score, state.shot.sharpness)
                    else -> stringResource(R.string.camera_score_pending)
                },
            )
        }
        LinearProgressIndicator(progress = { state.progress }, modifier = Modifier.fillMaxWidth())
        Text(
            stringResource(if (dark) R.string.camera_dark_hint else R.string.camera_capture_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        Button(onClick = onCapture, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(stringResource(R.string.camera_capture))
        }
    }
}

/** A stand-in camera preview: the target, blurred as the sample front camera sees it, or black when covered. */
@Composable
private fun Viewfinder(
    step: CameraStep,
    hotPixels: Int,
) {
    val description = stringResource(R.string.camera_preview_description)
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(VIEWFINDER_RATIO)
            .clip(RoundedCornerShape(16.dp))
            .background(if (step == CameraStep.DARK_FRAME) Color.Black else Color.White)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (step == CameraStep.DARK_FRAME) {
            Canvas(Modifier.fillMaxSize()) {
                repeat(hotPixels) { i ->
                    val x = size.width * (HOT_PIXEL_X + i * HOT_PIXEL_STEP)
                    drawCircle(Color.White, radius = 2.dp.toPx(), center = Offset(x, size.height * HOT_PIXEL_Y))
                }
            }
        } else {
            val blur = if (step.camera == CameraId.FRONT) FRONT_BLUR.dp else 0.dp
            Target(Modifier.fillMaxSize(TARGET_FILL).blur(blur), color = Color.Black)
        }
        Text(
            stringResource(step.labelRes()),
            modifier =
                Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = LABEL_ALPHA), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

/** A Siemens star, the usual focus target: sharp wedges that blur together when focus is off. */
@Composable
private fun Target(
    modifier: Modifier,
    color: Color,
) {
    Canvas(modifier.aspectRatio(1f)) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2
        for (wedge in 0 until STAR_WEDGES step 2) {
            val a1 = wedge * 2 * PI / STAR_WEDGES
            val a2 = (wedge + 1) * 2 * PI / STAR_WEDGES
            val path =
                Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(center.x + radius * cos(a1).toFloat(), center.y + radius * sin(a1).toFloat())
                    lineTo(center.x + radius * cos(a2).toFloat(), center.y + radius * sin(a2).toFloat())
                    close()
                }
            drawPath(path, color)
        }
    }
}

@Composable
private fun CameraResult(
    result: CameraCheckResult,
    onRunAgain: () -> Unit,
    onStartRepairCheck: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.camera_result_eyebrow), style = MaterialTheme.typography.labelLarge)
                Text(stringResource(R.string.camera_result_headline), style = MaterialTheme.typography.headlineSmall)
                Text(
                    stringResource(
                        R.string.checkup_verdict,
                        partName(ReplaceablePart.CAMERAS_AND_EARPIECE),
                        likelihoodWord(result.verdict),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                LikelihoodBar(result.verdict)
                LikelihoodChip(result.verdict)
                SampleDataNotice()
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                result.shots.forEach { ShotRow(it) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.camera_hot_pixels), style = MaterialTheme.typography.bodyLarge)
                    Text("${result.hotPixels}", fontWeight = FontWeight.Bold)
                }
                Text(
                    stringResource(R.string.camera_result_score_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.camera_result_causes), style = MaterialTheme.typography.titleMedium)
                listOf(R.string.camera_cause_film, R.string.camera_cause_seating, R.string.camera_cause_camera)
                    .forEachIndexed { index, cause ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("${index + 1}", fontWeight = FontWeight.Bold)
                            Text(stringResource(cause), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.checkup_next), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.camera_result_next_body), style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onStartRepairCheck,
                    ) { Text(stringResource(R.string.camera_result_run_repair_check)) }
                    OutlinedButton(onClick = onRunAgain) { Text(stringResource(R.string.camera_result_run_again)) }
                }
            }
        }
    }
}

@Composable
private fun ShotRow(shot: CameraShot) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                stringResource(
                    R.string.camera_result_shot,
                    stringResource(if (shot.camera == CameraId.FRONT) R.string.camera_front else R.string.camera_rear),
                    shot.distanceCm,
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(stringResource(R.string.camera_score, shot.sharpness), fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { shot.sharpness / MAX_SCORE },
            modifier = Modifier.fillMaxWidth(),
            color = if (shot.focusLocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            drawStopIndicator = {},
        )
        Text(
            stringResource(
                if (shot.focusLocked) R.string.camera_result_focus_locked else R.string.camera_result_focus_not_locked,
            ),
            style = MaterialTheme.typography.bodySmall,
            color =
                if (shot.focusLocked) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.error
                },
        )
    }
}

private fun CameraStep.labelRes(): Int =
    when (this) {
        CameraStep.FRONT_NEAR -> R.string.camera_step_front_near
        CameraStep.FRONT_FAR -> R.string.camera_step_front_far
        CameraStep.REAR_FAR -> R.string.camera_step_rear_far
        CameraStep.DARK_FRAME -> R.string.camera_step_dark
    }

private fun CameraStep.instructionRes(): Int =
    when (this) {
        CameraStep.FRONT_NEAR -> R.string.camera_step_front_near_instruction
        CameraStep.FRONT_FAR -> R.string.camera_step_front_far_instruction
        CameraStep.REAR_FAR -> R.string.camera_step_rear_far_instruction
        CameraStep.DARK_FRAME -> R.string.camera_step_dark_instruction
    }

private const val VIEWFINDER_RATIO = 4f / 3f
private const val TARGET_FILL = 0.8f
private const val FRONT_BLUR = 4
private const val LABEL_ALPHA = 0.5f
private const val STAR_WEDGES = 24
private const val MAX_SCORE = 100f
private const val HOT_PIXEL_X = 0.3f
private const val HOT_PIXEL_STEP = 0.37f
private const val HOT_PIXEL_Y = 0.6f
