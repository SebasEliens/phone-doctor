package io.github.sebaseliens.phonedoctor.feature.probes

import com.google.common.truth.Truth.assertThat
import io.github.sebaseliens.phonedoctor.core.data.sample.SamplePhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.HandlingStep
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TouchCheckViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val repository = SamplePhoneHealthRepository()

    private fun TouchCheckViewModel.tapThrough() {
        start()
        repeat(CALIBRATION_TAPS) { onCalibrationTap() }
    }

    @Test
    fun `runs intro, calibration, four timed steps, drag, then result`() =
        runTest(main.dispatcher) {
            val viewModel = TouchCheckViewModel(repository)
            val seen = mutableListOf<Any>()
            assertThat(viewModel.uiState.value).isEqualTo(TouchCheckUiState.Intro)

            viewModel.start()
            assertThat(viewModel.uiState.value).isEqualTo(TouchCheckUiState.Calibrating(taps = 0))
            viewModel.onCalibrationTap()
            assertThat(viewModel.uiState.value).isEqualTo(TouchCheckUiState.Calibrating(taps = 1))
            repeat(CALIBRATION_TAPS - 1) { viewModel.onCalibrationTap() }

            while (viewModel.uiState.value !is TouchCheckUiState.FingerDrag) {
                advanceTimeBy(TouchCheckViewModel.TICK_MILLIS)
                runCurrent()
                (viewModel.uiState.value as? TouchCheckUiState.Handling)?.let { seen += it.step }
            }
            assertThat(seen.distinct()).containsExactlyElementsIn(TimedSteps).inOrder()

            advanceTimeBy(TouchCheckViewModel.DRAG_SECONDS * TouchCheckViewModel.SECOND_MILLIS + 1)
            runCurrent()
            val result = viewModel.uiState.value as TouchCheckUiState.Result
            assertThat(result.result).isEqualTo(repository.runTouchCheck())
            assertThat(result.baselineSaved).isFalse()
        }

    @Test
    fun `a handling step ends with all its ghosts shown and the total counts earlier steps`() =
        runTest(main.dispatcher) {
            val viewModel = TouchCheckViewModel(repository)
            val expected = repository.runTouchCheck()
            viewModel.tapThrough()

            var lastHeld: TouchCheckUiState.Handling? = null
            while (viewModel.uiState.value !is TouchCheckUiState.FingerDrag) {
                advanceTimeBy(TouchCheckViewModel.TICK_MILLIS)
                runCurrent()
                val state = viewModel.uiState.value
                if (state is TouchCheckUiState.Handling && state.step == HandlingStep.HELD) lastHeld = state
            }

            val held = checkNotNull(lastHeld)
            val flat = expected.steps.first { it.step == HandlingStep.FLAT }.ghostTouches
            val heldCount = expected.steps.first { it.step == HandlingStep.HELD }.ghostTouches
            assertThat(held.progress).isEqualTo(1f)
            assertThat(held.secondsLeft).isEqualTo(0)
            assertThat(held.ghosts).hasSize(heldCount)
            assertThat(held.totalGhosts).isEqualTo(flat + heldCount)
        }

    @Test
    fun `next step skips ahead`() =
        runTest(main.dispatcher) {
            val viewModel = TouchCheckViewModel(repository)
            viewModel.tapThrough()
            advanceTimeBy(TouchCheckViewModel.CALIBRATION_PAUSE_MILLIS + 1)
            runCurrent()
            assertThat((viewModel.uiState.value as TouchCheckUiState.Handling).step).isEqualTo(HandlingStep.FLAT)

            viewModel.skipStep()
            runCurrent()
            assertThat((viewModel.uiState.value as TouchCheckUiState.Handling).step).isEqualTo(HandlingStep.HELD)
        }

    @Test
    fun `covering most of the screen in the drag finishes the check-up`() =
        runTest(main.dispatcher) {
            val viewModel = TouchCheckViewModel(repository)
            viewModel.tapThrough()
            advanceTimeBy(TouchCheckViewModel.CALIBRATION_PAUSE_MILLIS + 1)
            repeat(TimedSteps.size) {
                runCurrent()
                viewModel.skipStep()
            }
            runCurrent()
            assertThat(viewModel.uiState.value).isInstanceOf(TouchCheckUiState.FingerDrag::class.java)

            repeat(DRAG_COLUMNS * DRAG_ROWS) { viewModel.onDragCell(it) }
            runCurrent()
            assertThat(viewModel.uiState.value).isInstanceOf(TouchCheckUiState.Result::class.java)
        }

    @Test
    fun `save as baseline marks the result`() =
        runTest(main.dispatcher) {
            val viewModel = TouchCheckViewModel(repository)
            viewModel.tapThrough()
            advanceUntilIdle()

            viewModel.saveAsBaseline()

            assertThat((viewModel.uiState.value as TouchCheckUiState.Result).baselineSaved).isTrue()
        }

    @Test
    fun `running states ask before leaving, intro and result do not`() {
        assertThat(TouchCheckUiState.Intro.isRunning).isFalse()
        assertThat(TouchCheckUiState.Calibrating(1).isRunning).isTrue()
        assertThat(TouchCheckUiState.FingerDrag(emptySet(), 3).isRunning).isTrue()
    }

    @Test
    fun `drag cells map positions to the grid`() {
        val size =
            androidx.compose.ui.unit
                .IntSize(800, 1400)
        assertThat(
            dragCell(
                androidx.compose.ui.geometry
                    .Offset(0f, 0f),
                size,
            ),
        ).isEqualTo(0)
        assertThat(
            dragCell(
                androidx.compose.ui.geometry
                    .Offset(799f, 1399f),
                size,
            ),
        ).isEqualTo(DRAG_COLUMNS * DRAG_ROWS - 1)
        assertThat(
            dragCell(
                androidx.compose.ui.geometry
                    .Offset(-5f, 10f),
                size,
            ),
        ).isNull()
    }
}
