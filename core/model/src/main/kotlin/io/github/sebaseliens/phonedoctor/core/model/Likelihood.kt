package io.github.sebaseliens.phonedoctor.core.model

/**
 * The probability that a part is faulty, as a credible range [low, high] within 0..1.
 *
 * Every verdict carries one; a bare "faulty" is never shown. A wide range means the app has not
 * seen enough evidence yet, and [word] says so instead of naming a verdict.
 */
data class Likelihood(
    val low: Double,
    val high: Double,
) {
    init {
        require(low in 0.0..1.0 && high in 0.0..1.0 && low <= high) { "invalid range [$low, $high]" }
    }

    val width: Double get() = high - low

    val word: LikelihoodWord
        get() =
            when {
                width > NEEDS_MORE_DATA_WIDTH -> LikelihoodWord.NEEDS_MORE_DATA
                high < UNLIKELY_BELOW -> LikelihoodWord.UNLIKELY
                low >= LIKELY_FROM -> LikelihoodWord.LIKELY
                else -> LikelihoodWord.POSSIBLE
            }

    /** Whole percentages for display, e.g. "65–90%". */
    fun percentRange(): String = "${(low * PERCENT).toInt()}–${(high * PERCENT).toInt()}%"

    private companion object {
        const val NEEDS_MORE_DATA_WIDTH = 0.5
        const val UNLIKELY_BELOW = 0.2
        const val LIKELY_FROM = 0.5
        const val PERCENT = 100
    }
}

enum class LikelihoodWord { UNLIKELY, POSSIBLE, LIKELY, NEEDS_MORE_DATA }
