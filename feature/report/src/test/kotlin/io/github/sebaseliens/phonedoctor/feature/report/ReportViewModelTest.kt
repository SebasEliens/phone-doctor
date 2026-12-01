package io.github.sebaseliens.phonedoctor.feature.report

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ReportViewModelTest {
    @Test
    fun `starts with no data`() =
        runTest {
            ReportViewModel().uiState.test {
                assertThat(awaitItem()).isEqualTo(ReportUiState.NoData)
            }
        }
}
