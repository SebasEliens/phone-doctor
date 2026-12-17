package io.github.sebaseliens.phonedoctor.core.data.sample

import io.github.sebaseliens.phonedoctor.core.data.PhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.data.SampleScenario
import io.github.sebaseliens.phonedoctor.core.model.BatteryOverview
import io.github.sebaseliens.phonedoctor.core.model.CameraCheckResult
import io.github.sebaseliens.phonedoctor.core.model.DeviceProfile
import io.github.sebaseliens.phonedoctor.core.model.HealthOverview
import io.github.sebaseliens.phonedoctor.core.model.RepairCheckResult
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import io.github.sebaseliens.phonedoctor.core.model.TouchCheckResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/** In-memory sample data. State resets when the app process ends. */
@Singleton
class SamplePhoneHealthRepository
    @Inject
    constructor() : PhoneHealthRepository {
        override val profile: DeviceProfile = SampleData.fairphoneGen6

        private val _scenario = MutableStateFlow(SampleScenario.AFTER_THREE_WEEKS)
        override val scenario: StateFlow<SampleScenario> = _scenario.asStateFlow()

        private val _health = MutableStateFlow(SampleData.threeWeeksHealth)
        override val health: StateFlow<HealthOverview> = _health.asStateFlow()

        private val _battery = MutableStateFlow(SampleData.threeWeeksBattery)
        override val battery: StateFlow<BatteryOverview> = _battery.asStateFlow()

        override fun setScenario(scenario: SampleScenario) {
            _scenario.value = scenario
            when (scenario) {
                SampleScenario.FIRST_LAUNCH -> {
                    _health.value = SampleData.firstLaunchHealth
                    _battery.value = SampleData.firstLaunchBattery
                }

                SampleScenario.AFTER_THREE_WEEKS -> {
                    _health.value = SampleData.threeWeeksHealth
                    _battery.value = SampleData.threeWeeksBattery
                }
            }
        }

        override fun answerChargeLimit(userSetLimit: Boolean) {
            _battery.update { overview ->
                overview.copy(chargeLimit = overview.chargeLimit?.copy(userConfirmed = userSetLimit))
            }
        }

        override suspend fun runTouchCheck(): TouchCheckResult = SampleData.touchCheck()

        override suspend fun runCameraCheck(): CameraCheckResult = SampleData.cameraCheck

        override suspend fun runRepairCheck(swapped: ReplaceablePart): RepairCheckResult =
            SampleData.repairCheck(swapped)
    }
