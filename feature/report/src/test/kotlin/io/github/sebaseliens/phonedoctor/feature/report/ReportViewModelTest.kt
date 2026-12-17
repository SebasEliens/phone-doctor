package io.github.sebaseliens.phonedoctor.feature.report

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.github.sebaseliens.phonedoctor.core.data.SampleScenario
import io.github.sebaseliens.phonedoctor.core.data.sample.SamplePhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class ReportViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `after three weeks ranks three parts with links and leaves two unranked`() =
        runTest {
            val viewModel = ReportViewModel(SamplePhoneHealthRepository())
            viewModel.uiState.test {
                val state = awaitItem()
                assertThat(state.isEmpty).isFalse()
                assertThat(state.ranked.map { it.health.part })
                    .containsExactly(
                        ReplaceablePart.DISPLAY,
                        ReplaceablePart.USB_C_AND_LOUDSPEAKER,
                        ReplaceablePart.BATTERY,
                    ).inOrder()
                assertThat(state.ranked.all { it.links != null && it.health.evidence.isNotEmpty() }).isTrue()
                assertThat(state.notRanked.map { it.part })
                    .containsExactly(ReplaceablePart.CAMERAS_AND_EARPIECE, ReplaceablePart.TOP_UNIT)
            }
        }

    @Test
    fun `first launch has nothing ranked and every part unranked`() =
        runTest {
            val repository = SamplePhoneHealthRepository()
            val viewModel = ReportViewModel(repository)
            viewModel.uiState.test {
                awaitItem()
                repository.setScenario(SampleScenario.FIRST_LAUNCH)
                val state = expectMostRecentItem()
                assertThat(state.isEmpty).isTrue()
                assertThat(state.ranked).isEmpty()
                assertThat(state.notRanked).hasSize(ReplaceablePart.entries.size)
            }
        }
}
