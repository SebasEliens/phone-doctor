package io.github.sebaseliens.phonedoctor.feature.probes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.sebaseliens.phonedoctor.core.data.PhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.CameraCheckResult
import io.github.sebaseliens.phonedoctor.core.model.CameraId
import io.github.sebaseliens.phonedoctor.core.model.CameraShot
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Target distances: the front camera's closest focus on the Fairphone (Gen. 6), and arm's length. */
private const val NEAR_CM = 15
private const val FAR_CM = 40

/** The four captures of the camera check-up. The last one is a dark frame with both lenses covered. */
enum class CameraStep(
    val camera: CameraId?,
    val distanceCm: Int?,
) {
    FRONT_NEAR(CameraId.FRONT, NEAR_CM),
    FRONT_FAR(CameraId.FRONT, FAR_CM),
    REAR_FAR(CameraId.REAR, FAR_CM),
    DARK_FRAME(null, null),
}

sealed interface CameraCheckUiState {
    data object Intro : CameraCheckUiState

    /**
     * One simulated capture. [shot] (or [hotPixels] for the dark frame) is filled in once the
     * capture completes, so the score appears at the end of the step.
     */
    data class Capturing(
        val step: CameraStep,
        val progress: Float,
        val shot: CameraShot?,
        val hotPixels: Int?,
    ) : CameraCheckUiState

    data class Result(
        val result: CameraCheckResult,
    ) : CameraCheckUiState
}

val CameraCheckUiState.isRunning: Boolean get() = this is CameraCheckUiState.Capturing

/** The shot that matches a capture step, or null for the dark frame. */
internal fun CameraCheckResult.shotFor(step: CameraStep): CameraShot? =
    shots.firstOrNull { it.camera == step.camera && it.distanceCm == step.distanceCm }

@HiltViewModel
class CameraCheckViewModel
    @Inject
    constructor(
        private val repository: PhoneHealthRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<CameraCheckUiState>(CameraCheckUiState.Intro)
        val uiState: StateFlow<CameraCheckUiState> = _uiState.asStateFlow()

        private var result: Deferred<CameraCheckResult>? = null
        private var run: Job? = null

        /** Starts from the intro, or again from a result ("Run again"). */
        fun start() {
            if (_uiState.value.isRunning) return
            result = viewModelScope.async { repository.runCameraCheck() }
            run = viewModelScope.launch { runFrom(0) }
        }

        /** "Capture": ends the current step now. */
        fun capture() {
            val state = _uiState.value as? CameraCheckUiState.Capturing ?: return
            run?.cancel()
            run = viewModelScope.launch { runFrom(state.step.ordinal + 1) }
        }

        private suspend fun runFrom(first: Int) {
            val camera = checkNotNull(result).await()
            for (step in CameraStep.entries.drop(first)) {
                for (tick in 0..STEP_TICKS) {
                    _uiState.value =
                        CameraCheckUiState.Capturing(step, tick.toFloat() / STEP_TICKS, shot = null, hotPixels = null)
                    delay(TICK_MILLIS)
                }
                _uiState.value =
                    CameraCheckUiState.Capturing(
                        step = step,
                        progress = 1f,
                        shot = camera.shotFor(step),
                        hotPixels = if (step == CameraStep.DARK_FRAME) camera.hotPixels else null,
                    )
                delay(SCORE_SHOWN_MILLIS)
            }
            _uiState.value = CameraCheckUiState.Result(camera)
        }

        internal companion object {
            const val TICK_MILLIS = 150L
            const val STEP_TICKS = 20
            const val SCORE_SHOWN_MILLIS = 1200L
        }
    }
