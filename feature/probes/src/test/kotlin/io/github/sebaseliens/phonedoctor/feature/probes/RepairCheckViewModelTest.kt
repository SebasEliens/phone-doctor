package io.github.sebaseliens.phonedoctor.feature.probes

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.github.sebaseliens.phonedoctor.core.data.sample.SamplePhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.RepairOutcome
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RepairCheckViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val repository = SamplePhoneHealthRepository()
    private val sampleProfile = repository.profile

    @Test
    fun `defaults to the display and plans it with its neighbours`() {
        val state = RepairCheckViewModel(repository).uiState.value as RepairCheckUiState.Choosing
        assertThat(state.swapped).isEqualTo(ReplaceablePart.DISPLAY)
        assertThat(state.plan.first()).isEqualTo(ReplaceablePart.DISPLAY)
        assertThat(state.plan).contains(ReplaceablePart.CAMERAS_AND_EARPIECE)
    }

    @Test
    fun `every plan starts with the swapped part and has no repeats`() {
        ReplaceablePart.entries.forEach { part ->
            val plan = sampleProfile.repairPlan(part)
            assertThat(plan.first()).isEqualTo(part)
            assertThat(plan).containsNoDuplicates()
        }
    }

    @Test
    fun `runs each planned check in turn, then shows the result`() =
        runTest(main.dispatcher) {
            val viewModel = RepairCheckViewModel(repository)
            viewModel.uiState.test {
                assertThat(awaitItem()).isInstanceOf(RepairCheckUiState.Choosing::class.java)
                viewModel.run()
                advanceUntilIdle()

                val running = mutableListOf<RepairCheckUiState.Running>()
                var item = awaitItem()
                while (item is RepairCheckUiState.Running) {
                    running += item
                    item = awaitItem()
                }
                assertThat(running.map { it.current }.distinct())
                    .containsExactlyElementsIn(sampleProfile.repairPlan(ReplaceablePart.DISPLAY).indices)
                    .inOrder()
                val result = (item as RepairCheckUiState.Result).result
                assertThat(result).isEqualTo(repository.runRepairCheck(ReplaceablePart.DISPLAY))
                assertThat(result.items.map { it.outcome }).contains(RepairOutcome.NO_BASELINE_FAILS_SPEC)
            }
        }

    @Test
    fun `choosing another part replans, and restart returns to the choice`() =
        runTest(main.dispatcher) {
            val viewModel = RepairCheckViewModel(repository)
            viewModel.choose(ReplaceablePart.BATTERY)
            assertThat((viewModel.uiState.value as RepairCheckUiState.Choosing).plan)
                .isEqualTo(sampleProfile.repairPlan(ReplaceablePart.BATTERY))

            viewModel.run()
            advanceUntilIdle()
            assertThat(viewModel.uiState.value).isInstanceOf(RepairCheckUiState.Result::class.java)

            viewModel.restart()
            assertThat(
                (viewModel.uiState.value as RepairCheckUiState.Choosing).swapped,
            ).isEqualTo(ReplaceablePart.BATTERY)
        }
}
