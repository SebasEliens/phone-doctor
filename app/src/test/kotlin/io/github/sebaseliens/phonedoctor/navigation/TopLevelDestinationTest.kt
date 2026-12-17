package io.github.sebaseliens.phonedoctor.navigation

import com.google.common.truth.Truth.assertThat
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import io.github.sebaseliens.phonedoctor.feature.battery.BatteryRoute
import io.github.sebaseliens.phonedoctor.feature.dashboard.DashboardRoute
import io.github.sebaseliens.phonedoctor.feature.dashboard.PartDetailRoute
import io.github.sebaseliens.phonedoctor.feature.probes.ProbesRoute
import io.github.sebaseliens.phonedoctor.feature.probes.TouchCheckRoute
import io.github.sebaseliens.phonedoctor.feature.report.ReportRoute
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
    fun `there are three tabs and the report is not one`() {
        assertThat(TopLevelDestination.entries.map { it.key })
            .containsExactly(DashboardRoute, ProbesRoute, BatteryRoute)
            .inOrder()
    }

    @Test
    fun `a pushed screen keeps the tab it was opened from selected`() {
        assertThat(selectedTab(listOf(DashboardRoute, PartDetailRoute(ReplaceablePart.DISPLAY), ReportRoute)))
            .isEqualTo(TopLevelDestination.HEALTH)
        assertThat(selectedTab(listOf(DashboardRoute, ProbesRoute, TouchCheckRoute)))
            .isEqualTo(TopLevelDestination.CHECK_UPS)
    }
}
