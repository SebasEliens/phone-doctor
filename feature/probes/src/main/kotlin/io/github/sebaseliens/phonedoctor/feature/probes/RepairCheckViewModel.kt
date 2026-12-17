package io.github.sebaseliens.phonedoctor.feature.probes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.sebaseliens.phonedoctor.core.data.PhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.RepairCheckResult
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RepairCheckUiState {
    /** "Which part did you swap?" [plan] is the swapped part first, then the parts next to it. */
    data class Choosing(
        val swapped: ReplaceablePart,
        val plan: List<ReplaceablePart>,
    ) : RepairCheckUiState

    /** Runs through [plan]; parts before [current] are done, [progress] is for [current]. */
    data class Running(
        val swapped: ReplaceablePart,
        val plan: List<ReplaceablePart>,
        val current: Int,
        val progress: Float,
    ) : RepairCheckUiState

    data class Result(
        val result: RepairCheckResult,
    ) : RepairCheckUiState
}

val RepairCheckUiState.isRunning: Boolean get() = this is RepairCheckUiState.Running

/**
 * The swapped part plus the parts a swap can disturb: what sits behind or against it, and what the
 * opened phone exposes. Sample-build knowledge; it belongs in the device profile once that grows.
 */
@HiltViewModel
class RepairCheckViewModel
    @Inject
    constructor(
        private val repository: PhoneHealthRepository,
    ) : ViewModel() {
        private val _uiState =
            MutableStateFlow<RepairCheckUiState>(
                RepairCheckUiState.Choosing(DEFAULT_PART, repository.profile.repairPlan(DEFAULT_PART)),
            )
        val uiState: StateFlow<RepairCheckUiState> = _uiState.asStateFlow()

        private var run: Job? = null

        fun choose(part: ReplaceablePart) {
            if (_uiState.value !is RepairCheckUiState.Choosing) return
            _uiState.value = RepairCheckUiState.Choosing(part, repository.profile.repairPlan(part))
        }

        fun run() {
            val choosing = _uiState.value as? RepairCheckUiState.Choosing ?: return
            run =
                viewModelScope.launch {
                    choosing.plan.indices.forEach { index ->
                        for (tick in 0..TICKS_PER_PART) {
                            _uiState.value =
                                RepairCheckUiState.Running(
                                    choosing.swapped,
                                    choosing.plan,
                                    index,
                                    tick.toFloat() / TICKS_PER_PART,
                                )
                            delay(TICK_MILLIS)
                        }
                    }
                    _uiState.value = RepairCheckUiState.Result(repository.runRepairCheck(choosing.swapped))
                }
        }

        /** Back to the part choice, keeping the last choice. */
        fun restart() {
            run?.cancel()
            val swapped =
                when (val state = _uiState.value) {
                    is RepairCheckUiState.Choosing -> state.swapped
                    is RepairCheckUiState.Running -> state.swapped
                    is RepairCheckUiState.Result -> state.result.swapped
                }
            _uiState.value = RepairCheckUiState.Choosing(swapped, repository.profile.repairPlan(swapped))
        }

        internal companion object {
            val DEFAULT_PART = ReplaceablePart.DISPLAY
            const val TICK_MILLIS = 100L
            const val TICKS_PER_PART = 15
        }
    }
