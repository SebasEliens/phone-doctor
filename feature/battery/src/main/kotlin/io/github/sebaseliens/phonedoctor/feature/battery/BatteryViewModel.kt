package io.github.sebaseliens.phonedoctor.feature.battery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.sebaseliens.phonedoctor.core.data.PhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.BatteryOverview
import io.github.sebaseliens.phonedoctor.core.model.CapacityEstimate
import io.github.sebaseliens.phonedoctor.core.model.ChargeSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Everything the battery screen renders. The screen is a pure function of this state. */
sealed interface BatteryUiState {
    /** Nothing logged yet: explain that the app learns from charges and needs a few weeks. */
    data class Learning(
        val chargesLogged: Int,
        val chargesForFirstEstimate: Int,
    ) : BatteryUiState

    data class Logged(
        val daysLogged: Int,
        val capacity: CapacityEstimate?,
        val chargeLimit: ChargeLimitUi?,
        val sessions: List<ChargeSession>,
        val openSession: ChargeSession?,
    ) : BatteryUiState
}

/** The charge-limit question, or its answer once given (FC-001). */
data class ChargeLimitUi(
    val levelPercent: Int,
    val stoppedAtLevel: Int,
    val totalSessions: Int,
    val userSetLimit: Boolean?,
)

@HiltViewModel
class BatteryViewModel
    @Inject
    constructor(
        private val repository: PhoneHealthRepository,
    ) : ViewModel() {
        private val openSessionId = MutableStateFlow<Long?>(null)

        val uiState: StateFlow<BatteryUiState> =
            combine(repository.battery, openSessionId, ::toUiState)
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = toUiState(repository.battery.value, openSessionId.value),
                )

        fun answerChargeLimit(userSetLimit: Boolean) = repository.answerChargeLimit(userSetLimit)

        fun openSession(id: Long) {
            openSessionId.value = id
        }

        fun closeSession() {
            openSessionId.value = null
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L

            /** A first rough capacity estimate needs about this many charges (the mock's promise). */
            const val CHARGES_FOR_FIRST_ESTIMATE = 5
            const val DAY_MILLIS = 86_400_000L

            fun toUiState(
                overview: BatteryOverview,
                openSessionId: Long?,
            ): BatteryUiState {
                val sessions = overview.sessions.sortedByDescending { it.startedAtEpochMillis }
                if (overview.capacity == null && sessions.isEmpty()) {
                    return BatteryUiState.Learning(
                        chargesLogged = 0,
                        chargesForFirstEstimate = CHARGES_FOR_FIRST_ESTIMATE,
                    )
                }
                val span =
                    sessions.maxOfOrNull { it.startedAtEpochMillis }?.minus(
                        sessions.minOf { it.startedAtEpochMillis },
                    )
                return BatteryUiState.Logged(
                    daysLogged = span?.let { (it / DAY_MILLIS).toInt() + 1 } ?: 0,
                    capacity = overview.capacity,
                    chargeLimit =
                        overview.chargeLimit?.let { limit ->
                            ChargeLimitUi(
                                levelPercent = limit.levelPercent,
                                stoppedAtLevel = sessions.count { it.endPercent == limit.levelPercent },
                                totalSessions = sessions.size,
                                userSetLimit = limit.userConfirmed,
                            )
                        },
                    sessions = sessions,
                    openSession = sessions.firstOrNull { it.id == openSessionId },
                )
            }
        }
    }
