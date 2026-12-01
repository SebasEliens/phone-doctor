package io.github.sebaseliens.phonedoctor.feature.dashboard

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DashboardViewModelTest {
    @Test
    fun `starts with no data`() =
        runTest {
            DashboardViewModel().uiState.test {
                assertThat(awaitItem()).isEqualTo(DashboardUiState.NoData)
            }
        }
}
