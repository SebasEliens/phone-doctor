package io.github.sebaseliens.phonedoctor.core.model

/** Why a charge session ended. Only an unexplained stop counts as evidence against the USB-C port (FC-001). */
enum class ChargeEnd { CAPPED_BY_LIMIT, UNPLUGGED, FULL, INTERRUPTED }

data class ChargePoint(
    val minute: Int,
    val percent: Int,
)

data class ChargeSession(
    val id: Long,
    val startedAtEpochMillis: Long,
    val startPercent: Int,
    val endPercent: Int,
    val end: ChargeEnd,
    val curve: List<ChargePoint>,
) {
    val countsAgainstPort: Boolean get() = end == ChargeEnd.INTERRUPTED
}

/** Capacity as a credible interval that narrows as sessions accumulate. */
data class CapacityEstimate(
    val lowMah: Int,
    val highMah: Int,
    val designMah: Int,
    val usefulWidthMah: Int,
    val sessionsUsed: Int,
    val sessionsNeeded: Int,
) {
    val widthMah: Int get() = highMah - lowMah
    val needsMoreData: Boolean get() = widthMah > usefulWidthMah
}

/** The app noticed charges stopping at one level and asks the user whether they set a limit. */
data class ChargeLimit(
    val levelPercent: Int,
    val userConfirmed: Boolean?,
)

data class BatteryOverview(
    val capacity: CapacityEstimate?,
    val chargeLimit: ChargeLimit?,
    val sessions: List<ChargeSession>,
)
