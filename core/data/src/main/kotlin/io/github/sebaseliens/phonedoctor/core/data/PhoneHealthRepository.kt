package io.github.sebaseliens.phonedoctor.core.data

import io.github.sebaseliens.phonedoctor.core.model.BatteryOverview
import io.github.sebaseliens.phonedoctor.core.model.CameraCheckResult
import io.github.sebaseliens.phonedoctor.core.model.DeviceProfile
import io.github.sebaseliens.phonedoctor.core.model.HealthOverview
import io.github.sebaseliens.phonedoctor.core.model.RepairCheckResult
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import io.github.sebaseliens.phonedoctor.core.model.TouchCheckResult
import kotlinx.coroutines.flow.StateFlow

/**
 * The single source every screen reads. Today it is backed by sample data so the UI can be refined
 * before the collectors and estimators exist; the real implementation replaces the binding in
 * [di.DataModule] without touching any screen.
 */
interface PhoneHealthRepository {
    val profile: DeviceProfile
    val scenario: StateFlow<SampleScenario>
    val health: StateFlow<HealthOverview>
    val battery: StateFlow<BatteryOverview>

    fun setScenario(scenario: SampleScenario)

    fun answerChargeLimit(userSetLimit: Boolean)

    suspend fun runTouchCheck(): TouchCheckResult

    suspend fun runCameraCheck(): CameraCheckResult

    suspend fun runRepairCheck(swapped: ReplaceablePart): RepairCheckResult
}

/** Which sample story the app shows. Lets the UI be judged both empty and with history. */
enum class SampleScenario { FIRST_LAUNCH, AFTER_THREE_WEEKS }
