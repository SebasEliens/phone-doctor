package io.github.sebaseliens.phonedoctor.feature.probes

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.github.sebaseliens.phonedoctor.core.data.sample.SamplePhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.CameraId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CameraCheckViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val repository = SamplePhoneHealthRepository()

    @Test
    fun `runs the four captures in order, revealing each score, then the result`() =
        runTest(main.dispatcher) {
            val viewModel = CameraCheckViewModel(repository)
            val expected = repository.runCameraCheck()
            viewModel.uiState.test {
                assertThat(awaitItem()).isEqualTo(CameraCheckUiState.Intro)
                viewModel.start()
                advanceUntilIdle()

                val captures = mutableListOf<CameraCheckUiState.Capturing>()
                var item = awaitItem()
                while (item is CameraCheckUiState.Capturing) {
                    captures += item
                    item = awaitItem()
                }
                assertThat(item).isEqualTo(CameraCheckUiState.Result(expected))
                assertThat(captures.map { it.step }.distinct()).containsExactlyElementsIn(CameraStep.entries).inOrder()

                val revealed = captures.filter { it.shot != null || it.hotPixels != null }
                assertThat(revealed.map { it.step }).containsExactlyElementsIn(CameraStep.entries).inOrder()
                assertThat(revealed.first().shot?.camera).isEqualTo(CameraId.FRONT)
                assertThat(revealed.first().shot?.distanceCm).isEqualTo(15)
                assertThat(revealed.last().hotPixels).isEqualTo(expected.hotPixels)
            }
        }

    @Test
    fun `capture moves to the next step`() =
        runTest(main.dispatcher) {
            val viewModel = CameraCheckViewModel(repository)
            viewModel.start()
            runCurrent()
            assertThat((viewModel.uiState.value as CameraCheckUiState.Capturing).step).isEqualTo(CameraStep.FRONT_NEAR)

            viewModel.capture()
            runCurrent()

            assertThat((viewModel.uiState.value as CameraCheckUiState.Capturing).step).isEqualTo(CameraStep.FRONT_FAR)
        }
}
