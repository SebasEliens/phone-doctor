package io.github.sebaseliens.phonedoctor.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import io.github.sebaseliens.phonedoctor.R
import io.github.sebaseliens.phonedoctor.core.model.CheckUpKind
import io.github.sebaseliens.phonedoctor.feature.battery.BatteryRoute
import io.github.sebaseliens.phonedoctor.feature.dashboard.DashboardRoute
import io.github.sebaseliens.phonedoctor.feature.probes.CameraCheckRoute
import io.github.sebaseliens.phonedoctor.feature.probes.ProbesRoute
import io.github.sebaseliens.phonedoctor.feature.probes.RepairCheckRoute
import io.github.sebaseliens.phonedoctor.feature.probes.TouchCheckRoute

/** The tabs of the bottom navigation bar. The parts report is not a tab; Health opens it. */
enum class TopLevelDestination(
    val key: NavKey,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
) {
    HEALTH(DashboardRoute, R.string.nav_health, R.drawable.ic_nav_dashboard),
    CHECK_UPS(ProbesRoute, R.string.nav_check_ups, R.drawable.ic_nav_probes),
    BATTERY(BatteryRoute, R.string.nav_battery, R.drawable.ic_nav_battery),
}

/**
 * The back stack after selecting a tab: the start tab is always at the bottom, so system Back
 * from any other tab returns to it, and selecting the same tab twice does not stack it.
 */
fun backStackForTab(
    start: NavKey,
    target: NavKey,
): List<NavKey> = if (target == start) listOf(start) else listOf(start, target)

/** The tab to highlight: the last tab root on the stack, so a pushed screen keeps its tab lit. */
fun selectedTab(backStack: List<NavKey>): TopLevelDestination =
    backStack.asReversed().firstNotNullOfOrNull { key -> TopLevelDestination.entries.firstOrNull { it.key == key } }
        ?: TopLevelDestination.HEALTH

fun CheckUpKind.route(): NavKey =
    when (this) {
        CheckUpKind.TOUCH_SCREEN -> TouchCheckRoute
        CheckUpKind.CAMERAS -> CameraCheckRoute
        CheckUpKind.REPAIR_CHECK -> RepairCheckRoute
    }
