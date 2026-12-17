package io.github.sebaseliens.phonedoctor.feature.dashboard

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.github.sebaseliens.phonedoctor.core.data.SampleScenario
import io.github.sebaseliens.phonedoctor.core.data.sample.SamplePhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.CheckUpKind
import io.github.sebaseliens.phonedoctor.core.model.LikelihoodWord
import io.github.sebaseliens.phonedoctor.core.model.PartHealth
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class DashboardViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `after three weeks leads with the display and ranks all five parts`() =
        runTest {
            val viewModel = DashboardViewModel(SamplePhoneHealthRepository())
            viewModel.uiState.test {
                val state = awaitItem()
                assertThat(state.scenario).isEqualTo(SampleScenario.AFTER_THREE_WEEKS)
                assertThat(state.deviceName).isEqualTo("Fairphone (Gen. 6)")
                assertThat(state.hasVerdicts).isTrue()
                assertThat(state.lead?.part).isEqualTo(ReplaceablePart.DISPLAY)
                assertThat(state.lead?.faultLikelihood?.word).isEqualTo(LikelihoodWord.LIKELY)
                assertThat(state.parts.map { it.part })
                    .containsExactly(
                        ReplaceablePart.DISPLAY,
                        ReplaceablePart.USB_C_AND_LOUDSPEAKER,
                        ReplaceablePart.BATTERY,
                        ReplaceablePart.CAMERAS_AND_EARPIECE,
                        ReplaceablePart.TOP_UNIT,
                    ).inOrder()
                assertThat(state.parts.takeLast(2)).containsExactly(
                    PartHealth.NotChecked(ReplaceablePart.CAMERAS_AND_EARPIECE, CheckUpKind.CAMERAS),
                    PartHealth.NotChecked(ReplaceablePart.TOP_UNIT, null),
                )
            }
        }

    @Test
    fun `first launch shows no verdicts and every part not checked`() =
        runTest {
            val viewModel = DashboardViewModel(SamplePhoneHealthRepository())
            viewModel.uiState.test {
                awaitItem()
                viewModel.setScenario(SampleScenario.FIRST_LAUNCH)
                val state = expectMostRecentItem()
                assertThat(state.scenario).isEqualTo(SampleScenario.FIRST_LAUNCH)
                assertThat(state.hasVerdicts).isFalse()
                assertThat(state.lead).isNull()
                assertThat(state.parts).hasSize(ReplaceablePart.entries.size)
                assertThat(state.parts.all { it is PartHealth.NotChecked }).isTrue()
                assertThat(
                    state.parts.filterIsInstance<PartHealth.NotChecked>().mapNotNull { it.suggestedCheckUp },
                ).containsExactly(CheckUpKind.TOUCH_SCREEN, CheckUpKind.CAMERAS)
            }
        }

    @Test
    fun `switching back to three weeks restores the lead`() =
        runTest {
            val repository = SamplePhoneHealthRepository().apply { setScenario(SampleScenario.FIRST_LAUNCH) }
            val viewModel = DashboardViewModel(repository)
            viewModel.uiState.test {
                assertThat(awaitItem().lead).isNull()
                viewModel.setScenario(SampleScenario.AFTER_THREE_WEEKS)
                assertThat(expectMostRecentItem().lead?.part).isEqualTo(ReplaceablePart.DISPLAY)
            }
        }
}
