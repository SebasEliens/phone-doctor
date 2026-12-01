package io.github.sebaseliens.phonedoctor.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import io.github.sebaseliens.phonedoctor.R
import io.github.sebaseliens.phonedoctor.feature.battery.BatteryRoute
import io.github.sebaseliens.phonedoctor.feature.dashboard.DashboardRoute
import io.github.sebaseliens.phonedoctor.feature.probes.ProbesRoute
import io.github.sebaseliens.phonedoctor.feature.report.ReportRoute

/** The tabs of the bottom navigation bar. */
enum class TopLevelDestination(
    val key: NavKey,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
) {
    DASHBOARD(DashboardRoute, R.string.nav_dashboard, R.drawable.ic_nav_dashboard),
    BATTERY(BatteryRoute, R.string.nav_battery, R.drawable.ic_nav_battery),
    PROBES(ProbesRoute, R.string.nav_probes, R.drawable.ic_nav_probes),
    REPORT(ReportRoute, R.string.nav_report, R.drawable.ic_nav_report),
}

/**
 * The back stack after selecting a tab: the start tab is always at the bottom, so system Back
 * from any other tab returns to it, and selecting the same tab twice does not stack it.
 */
fun backStackForTab(
    start: NavKey,
    target: NavKey,
): List<NavKey> = if (target == start) listOf(start) else listOf(start, target)
