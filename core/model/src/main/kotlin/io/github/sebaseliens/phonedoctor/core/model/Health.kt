package io.github.sebaseliens.phonedoctor.core.model

/** One item of evidence behind a verdict: which signal, what it showed, and where it came from. */
data class Evidence(
    val signal: String,
    val finding: String,
    val source: EvidenceSource,
)

enum class EvidenceSource { PASSIVE_LOG, CHECK_UP, USER_ANSWER }

/** The app's current view of one replaceable part. */
sealed interface PartHealth {
    val part: ReplaceablePart

    /** No check-up or history covers this part yet. */
    data class NotChecked(
        override val part: ReplaceablePart,
        val suggestedCheckUp: CheckUpKind?,
    ) : PartHealth

    data class Assessed(
        override val part: ReplaceablePart,
        val faultLikelihood: Likelihood,
        val summary: String,
        val evidence: List<Evidence>,
        val cannotTell: List<String>,
        val nextSteps: List<String>,
    ) : PartHealth
}

/** Everything the Health tab and the parts report show. */
data class HealthOverview(
    val parts: List<PartHealth>,
) {
    /** Assessed parts, most likely faulty first. */
    val ranked: List<PartHealth.Assessed>
        get() = parts.filterIsInstance<PartHealth.Assessed>().sortedByDescending { it.faultLikelihood.high }

    val notRanked: List<PartHealth.NotChecked> get() = parts.filterIsInstance<PartHealth.NotChecked>()

    /** The part to lead with, if any is at least possibly faulty. */
    val mostLikelyCause: PartHealth.Assessed?
        get() =
            ranked.firstOrNull {
                it.faultLikelihood.word == LikelihoodWord.LIKELY ||
                    it.faultLikelihood.word == LikelihoodWord.POSSIBLE
            }
}

enum class CheckUpKind { TOUCH_SCREEN, CAMERAS, REPAIR_CHECK }
