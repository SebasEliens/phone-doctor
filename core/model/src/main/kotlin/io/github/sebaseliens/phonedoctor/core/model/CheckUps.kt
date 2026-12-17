package io.github.sebaseliens.phonedoctor.core.model

/** The steps of the guided touch check-up, from the FC-002 handling test. */
enum class HandlingStep { FLAT, HELD, FLEXED, PLUGGED_IN, FINGER_DRAG }

data class StepResult(
    val step: HandlingStep,
    val seconds: Int,
    val ghostTouches: Int,
) {
    val perMinute: Double get() = if (seconds == 0) 0.0 else ghostTouches * SECONDS_PER_MINUTE / seconds

    private companion object {
        const val SECONDS_PER_MINUTE = 60.0
    }
}

/** A touch the app did not attribute to the user, in panel units (synthetic in sample data). */
data class GhostTouch(
    val x: Int,
    val y: Int,
    val step: HandlingStep,
)

data class TouchCheckResult(
    val panelWidth: Int,
    val panelHeight: Int,
    val steps: List<StepResult>,
    val ghosts: List<GhostTouch>,
    /** Sensor row band and column band that hold most ghosts, in panel units, or null if none stand out. */
    val rowBand: IntRange?,
    val columnBand: IntRange?,
    val shareOnBands: Double,
    val verdict: Likelihood,
)

enum class CameraId { FRONT, REAR }

data class CameraShot(
    val camera: CameraId,
    val distanceCm: Int,
    val focusLocked: Boolean,
    /** Sharpness score 0..100; higher is sharper. */
    val sharpness: Int,
)

data class CameraCheckResult(
    val shots: List<CameraShot>,
    val hotPixels: Int,
    val verdict: Likelihood,
)

enum class RepairOutcome { FIXED, UNCHANGED, WORSE, NO_BASELINE_FAILS_SPEC, NO_BASELINE_MEETS_SPEC }

/** One line of a before-and-after repair check. [before] is null when no baseline was recorded. */
data class RepairCheckItem(
    val part: ReplaceablePart,
    val measure: String,
    val before: String?,
    val after: String,
    val outcome: RepairOutcome,
)

data class RepairCheckResult(
    val swapped: ReplaceablePart,
    val items: List<RepairCheckItem>,
    val conclusion: String,
)
