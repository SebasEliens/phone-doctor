package io.github.sebaseliens.phonedoctor.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class LikelihoodTest {
    @ParameterizedTest
    @CsvSource(
        "0.65, 0.90, LIKELY",
        "0.02, 0.10, UNLIKELY",
        "0.20, 0.45, POSSIBLE",
        "0.10, 0.80, NEEDS_MORE_DATA",
    )
    fun `the word follows the range`(
        low: Double,
        high: Double,
        word: LikelihoodWord,
    ) {
        assertThat(Likelihood(low, high).word).isEqualTo(word)
    }

    @Test
    fun `percent range is whole percentages`() {
        assertThat(Likelihood(0.65, 0.9).percentRange()).isEqualTo("65–90%")
    }

    @Test
    fun `an inverted range is rejected`() {
        assertThrows<IllegalArgumentException> { Likelihood(0.7, 0.3) }
    }

    @Test
    fun `overview ranks the most likely fault first`() {
        val display = assessed(ReplaceablePart.DISPLAY, 0.65, 0.9)
        val battery = assessed(ReplaceablePart.BATTERY, 0.02, 0.1)
        val overview =
            HealthOverview(listOf(battery, display, PartHealth.NotChecked(ReplaceablePart.TOP_UNIT, null)))
        assertThat(overview.ranked).containsExactly(display, battery).inOrder()
        assertThat(overview.mostLikelyCause).isEqualTo(display)
        assertThat(overview.notRanked.map { it.part }).containsExactly(ReplaceablePart.TOP_UNIT)
    }

    private fun assessed(
        part: ReplaceablePart,
        low: Double,
        high: Double,
    ) = PartHealth.Assessed(part, Likelihood(low, high), "", emptyList(), emptyList(), emptyList())
}
