package io.github.sebaseliens.phonedoctor.feature.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.sebaseliens.phonedoctor.core.data.PhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.HealthOverview
import io.github.sebaseliens.phonedoctor.core.model.PartHealth
import io.github.sebaseliens.phonedoctor.core.model.PartLinks
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** One assessed part in the report, with where to buy it and how to replace it. */
data class RankedPart(
    val health: PartHealth.Assessed,
    val links: PartLinks?,
)

/** What the parts report shows. */
data class ReportUiState(
    val deviceName: String,
    /** Assessed parts, most likely faulty first. */
    val ranked: List<RankedPart>,
    /** Parts no check-up or history covers yet. */
    val notRanked: List<PartHealth.NotChecked>,
) {
    val isEmpty: Boolean get() = ranked.isEmpty()
}

@HiltViewModel
class ReportViewModel
    @Inject
    constructor(
        private val repository: PhoneHealthRepository,
    ) : ViewModel() {
        val uiState: StateFlow<ReportUiState> =
            repository.health
                .map(::toUiState)
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    toUiState(repository.health.value),
                )

        private fun toUiState(health: HealthOverview) =
            ReportUiState(
                deviceName = repository.profile.name,
                ranked = health.ranked.map { RankedPart(it, repository.profile.partLinks[it.part]) },
                notRanked = health.notRanked,
            )

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
