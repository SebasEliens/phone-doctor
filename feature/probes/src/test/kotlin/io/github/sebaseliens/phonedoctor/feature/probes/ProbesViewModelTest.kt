package io.github.sebaseliens.phonedoctor.feature.probes

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ProbesViewModelTest {
    @Test
    fun `starts with no data`() =
        runTest {
            ProbesViewModel().uiState.test {
                assertThat(awaitItem()).isEqualTo(ProbesUiState.NoData)
            }
        }
}
