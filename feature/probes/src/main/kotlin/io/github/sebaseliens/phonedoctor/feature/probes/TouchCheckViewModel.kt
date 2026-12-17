package io.github.sebaseliens.phonedoctor.feature.probes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.sebaseliens.phonedoctor.core.data.PhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.GhostTouch
import io.github.sebaseliens.phonedoctor.core.model.HandlingStep
import io.github.sebaseliens.phonedoctor.core.model.TouchCheckResult
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.ceil
import kotlin.math.roundToInt

/** The touch check-up (FC-002 handling test) as a sequence of screens. */
sealed interface TouchCheckUiState {
    data object Intro : TouchCheckUiState

    /** "Tap the dot three times": real taps that teach the detector what the owner's taps look like. */
    data class Calibrating(
        val taps: Int,
    ) : TouchCheckUiState

    /** One timed handling step. [ghosts] are the ghost touches shown so far in this step. */
    data class Handling(
        val step: HandlingStep,
        val secondsLeft: Int,
        val progress: Float,
        val panelWidth: Int,
        val panelHeight: Int,
        val ghosts: List<GhostTouch>,
        val totalGhosts: Int,
    ) : TouchCheckUiState

    /** The finger drag over a grid of DRAG_COLUMNS × DRAG_ROWS cells; [covered] holds painted cell indices. */
    data class FingerDrag(
        val covered: Set<Int>,
        val secondsLeft: Int,
    ) : TouchCheckUiState {
        val coverage: Float get() = covered.size.toFloat() / (DRAG_COLUMNS * DRAG_ROWS)
    }

    data class Result(
        val result: TouchCheckResult,
        val baselineSaved: Boolean,
    ) : TouchCheckUiState
}

/** True while leaving would throw away a half-done check-up. */
val TouchCheckUiState.isRunning: Boolean
    get() =
        this is TouchCheckUiState.Calibrating ||
            this is TouchCheckUiState.Handling ||
            this is TouchCheckUiState.FingerDrag

/** The handling steps that run on a timer, in order; the finger drag follows them. */
internal val TimedSteps = listOf(HandlingStep.FLAT, HandlingStep.HELD, HandlingStep.FLEXED, HandlingStep.PLUGGED_IN)

/** Steps shown to the user, counting the finger drag. */
internal const val TOUCH_STEP_COUNT = 5

internal const val CALIBRATION_TAPS = 3
internal const val DRAG_COLUMNS = 8
internal const val DRAG_ROWS = 14

@HiltViewModel
class TouchCheckViewModel
    @Inject
    constructor(
        private val repository: PhoneHealthRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<TouchCheckUiState>(TouchCheckUiState.Intro)
        val uiState: StateFlow<TouchCheckUiState> = _uiState.asStateFlow()

        private var result: Deferred<TouchCheckResult>? = null
        private var run: Job? = null
        private var stepIndex = 0

        fun start() {
            if (_uiState.value != TouchCheckUiState.Intro) return
            // Sample build: the result is known up front and replayed step by step.
            result = viewModelScope.async { repository.runTouchCheck() }
            _uiState.value = TouchCheckUiState.Calibrating(taps = 0)
        }

        fun onCalibrationTap() {
            val state = _uiState.value as? TouchCheckUiState.Calibrating ?: return
            if (state.taps >= CALIBRATION_TAPS) return
            val taps = state.taps + 1
            _uiState.value = TouchCheckUiState.Calibrating(taps)
            if (taps == CALIBRATION_TAPS) {
                run =
                    viewModelScope.launch {
                        delay(CALIBRATION_PAUSE_MILLIS)
                        runStepsFrom(0)
                    }
            }
        }

        /** "Next step": ends the current handling step early. */
        fun skipStep() {
            if (_uiState.value !is TouchCheckUiState.Handling) return
            run?.cancel()
            run = viewModelScope.launch { runStepsFrom(stepIndex + 1) }
        }

        fun onDragCell(index: Int) {
            val state = _uiState.value as? TouchCheckUiState.FingerDrag ?: return
            if (index !in 0 until DRAG_COLUMNS * DRAG_ROWS || index in state.covered) return
            val next = state.copy(covered = state.covered + index)
            _uiState.value = next
            if (next.coverage >= DRAG_DONE_COVERAGE) finishDrag()
        }

        fun finishDrag() {
            if (_uiState.value !is TouchCheckUiState.FingerDrag) return
            run?.cancel()
            run = viewModelScope.launch { showResult() }
        }

        fun saveAsBaseline() {
            _uiState.update { state ->
                if (state is TouchCheckUiState.Result) state.copy(baselineSaved = true) else state
            }
        }

        private suspend fun runStepsFrom(first: Int) {
            val touch = checkNotNull(result).await()
            for (index in first until TimedSteps.size) {
                stepIndex = index
                runStep(touch, index)
            }
            runDrag()
        }

        private suspend fun runStep(
            touch: TouchCheckResult,
            index: Int,
        ) {
            val step = TimedSteps[index]
            val stepGhosts = touch.ghosts.filter { it.step == step }
            val before = touch.ghosts.count { it.step in TimedSteps.take(index) }
            for (tick in 0..STEP_TICKS) {
                val progress = tick.toFloat() / STEP_TICKS
                val shown = (stepGhosts.size * progress).roundToInt()
                _uiState.value =
                    TouchCheckUiState.Handling(
                        step = step,
                        secondsLeft = ceil(STEP_SECONDS * (1 - progress)).toInt(),
                        progress = progress,
                        panelWidth = touch.panelWidth,
                        panelHeight = touch.panelHeight,
                        ghosts = stepGhosts.take(shown),
                        totalGhosts = before + shown,
                    )
                if (tick < STEP_TICKS) delay(TICK_MILLIS)
            }
            delay(STEP_PAUSE_MILLIS)
        }

        private suspend fun runDrag() {
            for (secondsLeft in DRAG_SECONDS downTo 1) {
                _uiState.update { state ->
                    if (state is TouchCheckUiState.FingerDrag) {
                        state.copy(secondsLeft = secondsLeft)
                    } else {
                        TouchCheckUiState.FingerDrag(covered = emptySet(), secondsLeft = secondsLeft)
                    }
                }
                delay(SECOND_MILLIS)
            }
            showResult()
        }

        private suspend fun showResult() {
            _uiState.value = TouchCheckUiState.Result(checkNotNull(result).await(), baselineSaved = false)
        }

        internal companion object {
            /** Each handling step runs this long in the sample build; the real test takes 25 to 47 s. */
            const val STEP_SECONDS = 5
            const val TICK_MILLIS = 200L
            const val STEP_TICKS = (STEP_SECONDS * 1000 / TICK_MILLIS).toInt()
            const val STEP_PAUSE_MILLIS = 500L
            const val CALIBRATION_PAUSE_MILLIS = 400L
            const val DRAG_SECONDS = 10
            const val SECOND_MILLIS = 1000L
            const val DRAG_DONE_COVERAGE = 0.9f
        }
    }
