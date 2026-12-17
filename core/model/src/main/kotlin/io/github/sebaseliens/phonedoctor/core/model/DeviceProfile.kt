package io.github.sebaseliens.phonedoctor.core.model

/**
 * Everything specific to one phone model (ADR 0003, D1). The horizon supports one profile, the
 * Fairphone (Gen. 6); another phone gets the logger and a notice, not a guessed verdict.
 */
data class DeviceProfile(
    val name: String,
    val batteryDesignMah: Int,
    val touchPanelWidth: Int,
    val touchPanelHeight: Int,
    val frontCameraMinFocusCm: Int,
    val partLinks: Map<ReplaceablePart, PartLinks>,
    /** Parts a swap can disturb, e.g. the front camera sits behind a hole in the display. */
    val repairNeighbours: Map<ReplaceablePart, List<ReplaceablePart>>,
) {
    /** What a repair check measures after [swapped] is replaced: the part itself, then its neighbours. */
    fun repairPlan(swapped: ReplaceablePart): List<ReplaceablePart> =
        listOf(swapped) + repairNeighbours[swapped].orEmpty()
}

data class PartLinks(
    val sparePartUrl: String,
    val repairGuideUrl: String,
)
