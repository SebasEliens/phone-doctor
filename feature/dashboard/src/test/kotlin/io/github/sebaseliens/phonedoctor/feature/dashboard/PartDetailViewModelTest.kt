package io.github.sebaseliens.phonedoctor.feature.dashboard

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.github.sebaseliens.phonedoctor.core.data.SampleScenario
import io.github.sebaseliens.phonedoctor.core.data.sample.SamplePhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.CheckUpKind
import io.github.sebaseliens.phonedoctor.core.model.PartHealth
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class PartDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `display after three weeks shows evidence, links and the ghost touch map`() =
        runTest {
            val viewModel = PartDetailViewModel(ReplaceablePart.DISPLAY, SamplePhoneHealthRepository())
            viewModel.uiState.test {
                val state = expectMostRecentItem()
                val health = state.health as PartHealth.Assessed
                assertThat(health.evidence).isNotEmpty()
                assertThat(health.cannotTell).isNotEmpty()
                assertThat(health.nextSteps).isNotEmpty()
                assertThat(state.links?.repairGuideUrl).contains("display")
                val map = requireNotNull(state.touchMap)
                assertThat(map.ghosts).isNotEmpty()
                assertThat(map.rowBand).isNotNull()
                assertThat(map.columnBand).isNotNull()
            }
        }

    @Test
    fun `display on first launch is not checked and has no map`() =
        runTest {
            val repository = SamplePhoneHealthRepository().apply { setScenario(SampleScenario.FIRST_LAUNCH) }
            val viewModel = PartDetailViewModel(ReplaceablePart.DISPLAY, repository)
            viewModel.uiState.test {
                val state = expectMostRecentItem()
                assertThat(
                    state.health,
                ).isEqualTo(PartHealth.NotChecked(ReplaceablePart.DISPLAY, CheckUpKind.TOUCH_SCREEN))
                assertThat(state.touchMap).isNull()
            }
        }

    @Test
    fun `battery never loads a touch map`() =
        runTest {
            val viewModel = PartDetailViewModel(ReplaceablePart.BATTERY, SamplePhoneHealthRepository())
            viewModel.uiState.test {
                val state = expectMostRecentItem()
                assertThat(state.health).isInstanceOf(PartHealth.Assessed::class.java)
                assertThat(state.touchMap).isNull()
                assertThat(state.links).isNotNull()
            }
        }
}
