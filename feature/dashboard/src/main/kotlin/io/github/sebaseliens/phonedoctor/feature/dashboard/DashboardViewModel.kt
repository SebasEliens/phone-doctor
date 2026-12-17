package io.github.sebaseliens.phonedoctor.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.sebaseliens.phonedoctor.core.data.PhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.data.SampleScenario
import io.github.sebaseliens.phonedoctor.core.model.HealthOverview
import io.github.sebaseliens.phonedoctor.core.model.PartHealth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** What the Health tab shows. */
data class DashboardUiState(
    val deviceName: String,
    val scenario: SampleScenario,
    /** The part to lead with, or null when nothing is at least possibly faulty. */
    val lead: PartHealth.Assessed?,
    /** Every part: assessed ones most likely faulty first, then the unchecked ones. */
    val parts: List<PartHealth>,
) {
    val hasVerdicts: Boolean get() = parts.any { it is PartHealth.Assessed }
}

@HiltViewModel
class DashboardViewModel
    @Inject
    constructor(
        private val repository: PhoneHealthRepository,
    ) : ViewModel() {
        val uiState: StateFlow<DashboardUiState> =
            combine(repository.health, repository.scenario, ::toUiState)
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    toUiState(repository.health.value, repository.scenario.value),
                )

        fun setScenario(scenario: SampleScenario) = repository.setScenario(scenario)

        private fun toUiState(
            health: HealthOverview,
            scenario: SampleScenario,
        ) = DashboardUiState(
            deviceName = repository.profile.name,
            scenario = scenario,
            lead = health.mostLikelyCause,
            parts = health.ranked + health.notRanked,
        )

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
