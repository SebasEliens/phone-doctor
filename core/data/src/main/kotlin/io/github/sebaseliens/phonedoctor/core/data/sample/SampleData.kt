package io.github.sebaseliens.phonedoctor.core.data.sample

import io.github.sebaseliens.phonedoctor.core.model.BatteryOverview
import io.github.sebaseliens.phonedoctor.core.model.CameraCheckResult
import io.github.sebaseliens.phonedoctor.core.model.CameraId
import io.github.sebaseliens.phonedoctor.core.model.CameraShot
import io.github.sebaseliens.phonedoctor.core.model.CapacityEstimate
import io.github.sebaseliens.phonedoctor.core.model.ChargeEnd
import io.github.sebaseliens.phonedoctor.core.model.ChargeLimit
import io.github.sebaseliens.phonedoctor.core.model.ChargePoint
import io.github.sebaseliens.phonedoctor.core.model.ChargeSession
import io.github.sebaseliens.phonedoctor.core.model.CheckUpKind
import io.github.sebaseliens.phonedoctor.core.model.DeviceProfile
import io.github.sebaseliens.phonedoctor.core.model.Evidence
import io.github.sebaseliens.phonedoctor.core.model.EvidenceSource
import io.github.sebaseliens.phonedoctor.core.model.GhostTouch
import io.github.sebaseliens.phonedoctor.core.model.HandlingStep
import io.github.sebaseliens.phonedoctor.core.model.HealthOverview
import io.github.sebaseliens.phonedoctor.core.model.Likelihood
import io.github.sebaseliens.phonedoctor.core.model.PartHealth
import io.github.sebaseliens.phonedoctor.core.model.PartLinks
import io.github.sebaseliens.phonedoctor.core.model.RepairCheckItem
import io.github.sebaseliens.phonedoctor.core.model.RepairCheckResult
import io.github.sebaseliens.phonedoctor.core.model.RepairOutcome
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import io.github.sebaseliens.phonedoctor.core.model.StepResult
import io.github.sebaseliens.phonedoctor.core.model.TouchCheckResult
import kotlin.random.Random

/**
 * Sample content modelled on the field cases in docs/field-cases.md. Step counts follow the FC-002
 * handling test; ghost positions, camera scores and the capacity range are invented and marked so
 * in the UI. No real touch coordinates are used.
 */
internal object SampleData {
    private const val GUIDES = "https://support.fairphone.com/hc/en-us/articles/"

    // The shop refused automated fetches (HTTP 403), so this is the spare-parts page that
    // support.fairphone.com links to, not a verified per-part product page.
    private const val SPARE_PARTS = "https://www.fairphone.com/spare-parts"

    val fairphoneGen6 =
        DeviceProfile(
            name = "Fairphone (Gen. 6)",
            batteryDesignMah = 4300,
            touchPanelWidth = 1116,
            touchPanelHeight = 2484,
            frontCameraMinFocusCm = 15,
            partLinks =
                mapOf(
                    ReplaceablePart.BATTERY to
                        PartLinks(
                            SPARE_PARTS,
                            GUIDES + "37412807551634-How-to-replace-the-battery-in-The-Fairphone-Gen-6",
                        ),
                    ReplaceablePart.DISPLAY to
                        PartLinks(
                            SPARE_PARTS,
                            GUIDES + "37413275466514-How-to-replace-the-display-in-The-Fairphone-Gen-6-Gen-6",
                        ),
                    ReplaceablePart.USB_C_AND_LOUDSPEAKER to
                        PartLinks(
                            SPARE_PARTS,
                            GUIDES +
                                "37414829560338-How-to-replace-the-loudspeaker-" +
                                "and-USB-C-port-in-The-Fairphone-Gen-6-Gen-6",
                        ),
                    ReplaceablePart.CAMERAS_AND_EARPIECE to
                        PartLinks(
                            SPARE_PARTS,
                            GUIDES +
                                "37414424145426-How-to-replace-the-cameras-and-earpiece-in-The-Fairphone-Gen-6-Gen-6",
                        ),
                    ReplaceablePart.TOP_UNIT to
                        PartLinks(
                            SPARE_PARTS,
                            GUIDES + "37413713745042-How-to-replace-the-top-unit-in-The-Fairphone-Gen-6-Gen-6",
                        ),
                ),
            repairNeighbours =
                mapOf(
                    ReplaceablePart.DISPLAY to
                        listOf(ReplaceablePart.CAMERAS_AND_EARPIECE, ReplaceablePart.USB_C_AND_LOUDSPEAKER),
                    ReplaceablePart.BATTERY to listOf(ReplaceablePart.USB_C_AND_LOUDSPEAKER, ReplaceablePart.DISPLAY),
                    ReplaceablePart.USB_C_AND_LOUDSPEAKER to listOf(ReplaceablePart.BATTERY),
                    ReplaceablePart.CAMERAS_AND_EARPIECE to listOf(ReplaceablePart.DISPLAY, ReplaceablePart.TOP_UNIT),
                    ReplaceablePart.TOP_UNIT to listOf(ReplaceablePart.CAMERAS_AND_EARPIECE),
                ),
        )

    val firstLaunchHealth =
        HealthOverview(
            listOf(
                PartHealth.NotChecked(ReplaceablePart.BATTERY, null),
                PartHealth.NotChecked(ReplaceablePart.DISPLAY, CheckUpKind.TOUCH_SCREEN),
                PartHealth.NotChecked(ReplaceablePart.USB_C_AND_LOUDSPEAKER, null),
                PartHealth.NotChecked(ReplaceablePart.CAMERAS_AND_EARPIECE, CheckUpKind.CAMERAS),
                PartHealth.NotChecked(ReplaceablePart.TOP_UNIT, null),
            ),
        )

    val threeWeeksHealth =
        HealthOverview(
            listOf(
                PartHealth.Assessed(
                    part = ReplaceablePart.DISPLAY,
                    faultLikelihood = Likelihood(0.65, 0.90),
                    summary =
                        "Ghost touches land on one sensor row and one column, " +
                            "and come more often when the phone is held or flexed.",
                    evidence =
                        listOf(
                            Evidence(
                                "Touch check-up",
                                "62 of 63 ghost touches came while the phone was held, flexed or plugged in",
                                EvidenceSource.CHECK_UP,
                            ),
                            Evidence(
                                "Touch check-up",
                                "70% of ghost touches lie on one row near the bottom of the screen",
                                EvidenceSource.CHECK_UP,
                            ),
                            Evidence(
                                "Touch check-up",
                                "Ghost touches last 15 ms or less; your own taps last 50 to 80 ms",
                                EvidenceSource.CHECK_UP,
                            ),
                            Evidence(
                                "Finger drag",
                                "No dead zones: the whole screen follows your finger",
                                EvidenceSource.CHECK_UP,
                            ),
                        ),
                    cannotTell =
                        listOf(
                            "Whether the fault is in the panel or in its connector",
                            "Whether a swollen battery presses on the display",
                        ),
                    nextSteps =
                        listOf(
                            "Look at the battery for swelling when the back cover is off",
                            "Replace the display module",
                            "Run the repair check after the swap",
                        ),
                ),
                PartHealth.Assessed(
                    part = ReplaceablePart.BATTERY,
                    faultLikelihood = Likelihood(0.03, 0.12),
                    summary = "Charging looks normal. The capacity estimate still needs more charges.",
                    evidence =
                        listOf(
                            Evidence(
                                "Charge sessions",
                                "9 sessions logged, none interrupted",
                                EvidenceSource.PASSIVE_LOG,
                            ),
                            Evidence(
                                "Charge limit",
                                "Charges stop at 80%, the limit you set",
                                EvidenceSource.USER_ANSWER,
                            ),
                        ),
                    cannotTell = listOf("Whether the battery is swollen; only a look can tell"),
                    nextSteps = listOf("Keep charging as usual; the estimate narrows with each charge"),
                ),
                PartHealth.Assessed(
                    part = ReplaceablePart.USB_C_AND_LOUDSPEAKER,
                    faultLikelihood = Likelihood(0.04, 0.15),
                    summary = "Every stop at 80% matches your charge limit. No charge broke off.",
                    evidence =
                        listOf(Evidence("Charge sessions", "0 of 9 sessions interrupted", EvidenceSource.PASSIVE_LOG)),
                    cannotTell = listOf("The loudspeaker; it has no check-up yet"),
                    nextSteps = emptyList(),
                ),
                PartHealth.NotChecked(ReplaceablePart.CAMERAS_AND_EARPIECE, CheckUpKind.CAMERAS),
                PartHealth.NotChecked(ReplaceablePart.TOP_UNIT, null),
            ),
        )

    val firstLaunchBattery = BatteryOverview(capacity = null, chargeLimit = null, sessions = emptyList())

    private const val DAY_MILLIS = 86_400_000L
    private const val LAST_SESSION_EPOCH_MILLIS = 1_797_400_000_000L

    val threeWeeksBattery =
        BatteryOverview(
            capacity =
                CapacityEstimate(
                    lowMah = 3720,
                    highMah = 4360,
                    designMah = 4300,
                    usefulWidthMah = 215,
                    sessionsUsed = 9,
                    sessionsNeeded = 40,
                ),
            chargeLimit = ChargeLimit(levelPercent = 80, userConfirmed = null),
            sessions =
                listOf(
                    session(1, 0, 34, 80, ChargeEnd.CAPPED_BY_LIMIT),
                    session(2, 1, 51, 80, ChargeEnd.CAPPED_BY_LIMIT),
                    session(3, 2, 22, 64, ChargeEnd.UNPLUGGED),
                    session(4, 3, 40, 80, ChargeEnd.CAPPED_BY_LIMIT),
                    session(5, 5, 18, 80, ChargeEnd.CAPPED_BY_LIMIT),
                    session(6, 6, 47, 71, ChargeEnd.UNPLUGGED),
                    session(7, 8, 29, 100, ChargeEnd.FULL),
                    session(8, 10, 36, 80, ChargeEnd.CAPPED_BY_LIMIT),
                    session(9, 12, 25, 80, ChargeEnd.CAPPED_BY_LIMIT),
                ),
        )

    private fun session(
        id: Long,
        daysAgo: Int,
        start: Int,
        end: Int,
        how: ChargeEnd,
    ): ChargeSession {
        // Fast up to 70%, slower above it, as a lithium-ion constant-current/constant-voltage charge.
        val curve = mutableListOf(ChargePoint(0, start))
        var minute = 0
        var percent = start
        while (percent < end) {
            minute += 5
            percent = minOf(end, percent + if (percent < 70) 6 else 3)
            curve += ChargePoint(minute, percent)
        }
        return ChargeSession(id, LAST_SESSION_EPOCH_MILLIS - daysAgo * DAY_MILLIS, start, end, how, curve)
    }

    fun touchCheck(): TouchCheckResult {
        val steps =
            listOf(
                StepResult(HandlingStep.FLAT, 47, 1),
                StepResult(HandlingStep.HELD, 47, 21),
                StepResult(HandlingStep.FLEXED, 29, 13),
                StepResult(HandlingStep.PLUGGED_IN, 25, 28),
                StepResult(HandlingStep.FINGER_DRAG, 26, 0),
            )
        val random = Random(seed = 2)
        val ghosts =
            steps.flatMap { step ->
                List(step.ghostTouches) {
                    when (random.nextInt(100)) {
                        in 0 until 70 -> GhostTouch(random.nextInt(0, 1116), random.nextInt(2150, 2210), step.step)
                        in 70 until 89 -> GhostTouch(random.nextInt(330, 370), random.nextInt(0, 2484), step.step)
                        else -> GhostTouch(random.nextInt(0, 1116), random.nextInt(0, 2484), step.step)
                    }
                }
            }
        return TouchCheckResult(
            panelWidth = 1116,
            panelHeight = 2484,
            steps = steps,
            ghosts = ghosts,
            rowBand = 2150..2210,
            columnBand = 330..370,
            shareOnBands = 0.89,
            verdict = Likelihood(0.65, 0.90),
        )
    }

    val cameraCheck =
        CameraCheckResult(
            shots =
                listOf(
                    CameraShot(CameraId.FRONT, 15, focusLocked = false, sharpness = 41),
                    CameraShot(CameraId.FRONT, 40, focusLocked = false, sharpness = 38),
                    CameraShot(CameraId.REAR, 40, focusLocked = true, sharpness = 86),
                ),
            hotPixels = 2,
            verdict = Likelihood(0.15, 0.55),
        )

    fun repairCheck(swapped: ReplaceablePart): RepairCheckResult =
        when (swapped) {
            ReplaceablePart.DISPLAY -> {
                RepairCheckResult(
                    swapped = swapped,
                    items =
                        listOf(
                            RepairCheckItem(
                                ReplaceablePart.DISPLAY,
                                "Ghost touches while held",
                                "27 per minute",
                                "0 per minute",
                                RepairOutcome.FIXED,
                            ),
                            RepairCheckItem(
                                ReplaceablePart.DISPLAY,
                                "Dead zones in a finger drag",
                                "none",
                                "none",
                                RepairOutcome.UNCHANGED,
                            ),
                            RepairCheckItem(
                                ReplaceablePart.CAMERAS_AND_EARPIECE,
                                "Front camera focus at 15 cm",
                                null,
                                "does not lock",
                                RepairOutcome.NO_BASELINE_FAILS_SPEC,
                            ),
                            RepairCheckItem(
                                ReplaceablePart.USB_C_AND_LOUDSPEAKER,
                                "Charging",
                                "stops at 80%",
                                "stops at 80%",
                                RepairOutcome.UNCHANGED,
                            ),
                        ),
                    conclusion =
                        "The new display cured the ghost touches. " +
                            "The front camera does not focus at 15 cm, which it should. " +
                            "Check that no film or adhesive covers the camera hole in the new display " +
                            "before you order a camera.",
                )
            }

            else -> {
                RepairCheckResult(
                    swapped = swapped,
                    items = emptyList(),
                    conclusion = "No earlier check-up covers this part, so there is nothing to compare yet.",
                )
            }
        }
}
