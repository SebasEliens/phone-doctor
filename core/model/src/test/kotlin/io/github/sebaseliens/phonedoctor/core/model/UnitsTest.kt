package io.github.sebaseliens.phonedoctor.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class UnitsTest {
    @ParameterizedTest
    @CsvSource("0, 0.0", "1500000, 1.5", "-250000, -0.25")
    fun `micro-amps convert to amps`(
        microAmps: Long,
        amps: Double,
    ) {
        assertThat(MicroAmps(microAmps).toAmps()).isWithin(1e-12).of(amps)
    }

    @Test
    fun `charge counter converts to milliamp-hours`() {
        assertThat(MicroAmpHours(4_412_000).toMilliAmpHours()).isWithin(1e-9).of(4412.0)
    }

    @Test
    fun `voltage converts to volts`() {
        assertThat(MilliVolts(3_870).toVolts()).isWithin(1e-12).of(3.87)
    }

    @Test
    fun `battery temperature converts to celsius`() {
        assertThat(DeciCelsius(312).toCelsius()).isWithin(1e-12).of(31.2)
    }

    @Test
    fun `every part names at least one component`() {
        ReplaceablePart.entries.forEach { assertThat(it.components).isNotEmpty() }
    }
}
