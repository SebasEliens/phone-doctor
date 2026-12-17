package io.github.sebaseliens.phonedoctor.feature.probes

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.sebaseliens.phonedoctor.core.data.sample.SamplePhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.CameraCheckResult
import io.github.sebaseliens.phonedoctor.core.model.CameraId
import io.github.sebaseliens.phonedoctor.core.model.CameraShot
import io.github.sebaseliens.phonedoctor.core.model.GhostTouch
import io.github.sebaseliens.phonedoctor.core.model.HandlingStep
import io.github.sebaseliens.phonedoctor.core.model.Likelihood
import io.github.sebaseliens.phonedoctor.core.model.RepairCheckItem
import io.github.sebaseliens.phonedoctor.core.model.RepairCheckResult
import io.github.sebaseliens.phonedoctor.core.model.RepairOutcome
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import io.github.sebaseliens.phonedoctor.core.model.StepResult
import io.github.sebaseliens.phonedoctor.core.model.TouchCheckResult

// Previews of the check-up screens, with invented fixtures. Kept apart so the screens stay short.

private val sampleProfile = SamplePhoneHealthRepository().profile

private val touchPreviewResult =
    TouchCheckResult(
        panelWidth = 1116,
        panelHeight = 2484,
        steps =
            listOf(
                StepResult(HandlingStep.FLAT, 47, 1),
                StepResult(HandlingStep.HELD, 47, 21),
                StepResult(HandlingStep.PLUGGED_IN, 25, 28),
                StepResult(HandlingStep.FINGER_DRAG, 26, 0),
            ),
        ghosts = List(40) { GhostTouch((it * 97) % 1116, 2150 + it % 60, HandlingStep.HELD) },
        rowBand = 2150..2210,
        columnBand = 330..370,
        shareOnBands = 0.89,
        verdict = Likelihood(0.65, 0.90),
    )

@Preview(showBackground = true)
@Composable
private fun TouchIntroPreview() {
    MaterialTheme { TouchCheckContent(TouchCheckUiState.Intro, TouchCheckActions()) }
}

@Preview(showBackground = true)
@Composable
private fun TouchHandlingPreview() {
    MaterialTheme {
        TouchCheckContent(
            TouchCheckUiState.Handling(HandlingStep.HELD, 3, 0.4f, 1116, 2484, touchPreviewResult.ghosts.take(8), 9),
            TouchCheckActions(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TouchDragPreview() {
    MaterialTheme { TouchCheckContent(TouchCheckUiState.FingerDrag((0 until 40).toSet(), 7), TouchCheckActions()) }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun TouchResultPreview() {
    MaterialTheme {
        TouchCheckContent(
            TouchCheckUiState.Result(touchPreviewResult, baselineSaved = false),
            TouchCheckActions(),
        )
    }
}

private val cameraPreviewResult =
    CameraCheckResult(
        shots =
            listOf(
                CameraShot(CameraId.FRONT, 15, focusLocked = false, sharpness = 41),
                CameraShot(CameraId.FRONT, 40, focusLocked = false, sharpness = 38),
                CameraShot(CameraId.REAR, 40, focusLocked = true, sharpness = 86),
            ),
        hotPixels = 2,
        verdict = Likelihood(0.15, 0.55),
    )

@Preview(showBackground = true)
@Composable
private fun CameraIntroPreview() {
    MaterialTheme { CameraCheckContent(CameraCheckUiState.Intro, {}, {}, {}, {}) }
}

@Preview(showBackground = true)
@Composable
private fun CameraCapturingPreview() {
    MaterialTheme {
        val capturing = CameraCheckUiState.Capturing(CameraStep.FRONT_NEAR, 1f, cameraPreviewResult.shots[0], null)
        CameraCheckContent(capturing, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun CameraResultPreview() {
    MaterialTheme { CameraCheckContent(CameraCheckUiState.Result(cameraPreviewResult), {}, {}, {}, {}) }
}

private val repairPreviewResult =
    RepairCheckResult(
        swapped = ReplaceablePart.DISPLAY,
        items =
            listOf(
                RepairCheckItem(
                    ReplaceablePart.DISPLAY,
                    "Ghost touches while held",
                    "27 per minute",
                    "0 per minute",
                    RepairOutcome.FIXED,
                ),
                RepairCheckItem(
                    ReplaceablePart.CAMERAS_AND_EARPIECE,
                    "Front camera focus at 15 cm",
                    null,
                    "does not lock",
                    RepairOutcome.NO_BASELINE_FAILS_SPEC,
                ),
            ),
        conclusion =
            "The new display cured the ghost touches. " +
                "The front camera does not focus at 15 cm, which it should.",
    )

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun RepairChoosingPreview() {
    MaterialTheme {
        RepairCheckContent(
            RepairCheckUiState.Choosing(ReplaceablePart.DISPLAY, sampleProfile.repairPlan(ReplaceablePart.DISPLAY)),
            {},
            {},
            {},
            {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RepairRunningPreview() {
    MaterialTheme {
        RepairCheckContent(
            RepairCheckUiState.Running(
                ReplaceablePart.DISPLAY,
                sampleProfile.repairPlan(ReplaceablePart.DISPLAY),
                1,
                0.4f,
            ),
            {},
            {},
            {},
            {},
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun RepairResultPreview() {
    MaterialTheme { RepairCheckContent(RepairCheckUiState.Result(repairPreviewResult), {}, {}, {}, {}) }
}
