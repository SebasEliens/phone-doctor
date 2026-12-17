package io.github.sebaseliens.phonedoctor.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.sebaseliens.phonedoctor.core.data.PhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.HealthOverview
import io.github.sebaseliens.phonedoctor.core.model.PartHealth
import io.github.sebaseliens.phonedoctor.core.model.PartLinks
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import io.github.sebaseliens.phonedoctor.core.model.TouchCheckResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What the detail screen of one part shows. */
data class PartDetailUiState(
    val health: PartHealth,
    val links: PartLinks?,
    /** Where the last touch check-up saw ghost touches; only for an assessed display. */
    val touchMap: TouchCheckResult?,
)

@HiltViewModel(assistedFactory = PartDetailViewModel.Factory::class)
class PartDetailViewModel
    @AssistedInject
    constructor(
        @Assisted private val part: ReplaceablePart,
        private val repository: PhoneHealthRepository,
    ) : ViewModel() {
        private val touchCheck = MutableStateFlow<TouchCheckResult?>(null)

        val uiState: StateFlow<PartDetailUiState> =
            combine(repository.health, touchCheck, ::toUiState)
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    toUiState(repository.health.value, null),
                )

        init {
            if (part == ReplaceablePart.DISPLAY) {
                viewModelScope.launch { touchCheck.value = repository.runTouchCheck() }
            }
        }

        private fun toUiState(
            health: HealthOverview,
            touch: TouchCheckResult?,
        ): PartDetailUiState {
            val partHealth = health.parts.firstOrNull { it.part == part } ?: PartHealth.NotChecked(part, null)
            return PartDetailUiState(
                health = partHealth,
                links = repository.profile.partLinks[part],
                touchMap = touch.takeIf { partHealth is PartHealth.Assessed },
            )
        }

        @AssistedFactory
        interface Factory {
            fun create(part: ReplaceablePart): PartDetailViewModel
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
