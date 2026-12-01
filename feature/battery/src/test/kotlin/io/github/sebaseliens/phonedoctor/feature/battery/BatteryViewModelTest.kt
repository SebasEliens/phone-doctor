package io.github.sebaseliens.phonedoctor.feature.battery

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class BatteryViewModelTest {
    @Test
    fun `starts with no data`() =
        runTest {
            BatteryViewModel().uiState.test {
                assertThat(awaitItem()).isEqualTo(BatteryUiState.NoData)
            }
        }
}
