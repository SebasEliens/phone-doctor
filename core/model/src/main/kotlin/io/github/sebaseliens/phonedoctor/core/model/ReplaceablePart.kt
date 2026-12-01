package io.github.sebaseliens.phonedoctor.core.model

/**
 * The user-replaceable modules of a Fairphone (Gen. 6) that the doctor reasons about.
 *
 * Each verdict and finding is attached to one of these. The mapping to concrete spare-part
 * SKUs, shop links and repair guides is added in milestone M5.
 */
enum class ReplaceablePart(
    val components: List<String>,
) {
    BATTERY(listOf("battery")),
    DISPLAY(listOf("display", "touch panel")),
    USB_C_AND_LOUDSPEAKER(listOf("USB-C port", "loudspeaker")),
    CAMERAS_AND_EARPIECE(listOf("rear cameras", "front camera", "earpiece")),
    TOP_UNIT(listOf("flash", "time-of-flight sensor")),
}
