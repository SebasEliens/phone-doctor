package io.github.sebaseliens.phonedoctor.navigation

import com.google.common.truth.Truth.assertThat
import io.github.sebaseliens.phonedoctor.feature.battery.BatteryRoute
import io.github.sebaseliens.phonedoctor.feature.dashboard.DashboardRoute
import org.junit.Test

class TopLevelDestinationTest {
    @Test
    fun `selecting the start tab leaves only the start tab`() {
        assertThat(backStackForTab(DashboardRoute, DashboardRoute)).containsExactly(DashboardRoute)
    }

    @Test
    fun `selecting another tab keeps the start tab underneath`() {
        assertThat(backStackForTab(DashboardRoute, BatteryRoute))
            .containsExactly(DashboardRoute, BatteryRoute)
            .inOrder()
    }

    @Test
    fun `tabs have distinct keys`() {
        val keys = TopLevelDestination.entries.map { it.key }
        assertThat(keys).containsNoDuplicates()
    }
}
