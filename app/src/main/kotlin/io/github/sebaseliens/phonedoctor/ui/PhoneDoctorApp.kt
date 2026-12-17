package io.github.sebaseliens.phonedoctor.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.sebaseliens.phonedoctor.feature.battery.BatteryRoute
import io.github.sebaseliens.phonedoctor.feature.battery.BatteryScreen
import io.github.sebaseliens.phonedoctor.feature.dashboard.DashboardRoute
import io.github.sebaseliens.phonedoctor.feature.dashboard.DashboardScreen
import io.github.sebaseliens.phonedoctor.feature.dashboard.PartDetailRoute
import io.github.sebaseliens.phonedoctor.feature.dashboard.PartDetailScreen
import io.github.sebaseliens.phonedoctor.feature.probes.CameraCheckRoute
import io.github.sebaseliens.phonedoctor.feature.probes.CameraCheckScreen
import io.github.sebaseliens.phonedoctor.feature.probes.ProbesRoute
import io.github.sebaseliens.phonedoctor.feature.probes.ProbesScreen
import io.github.sebaseliens.phonedoctor.feature.probes.RepairCheckRoute
import io.github.sebaseliens.phonedoctor.feature.probes.RepairCheckScreen
import io.github.sebaseliens.phonedoctor.feature.probes.TouchCheckRoute
import io.github.sebaseliens.phonedoctor.feature.probes.TouchCheckScreen
import io.github.sebaseliens.phonedoctor.feature.report.ReportRoute
import io.github.sebaseliens.phonedoctor.feature.report.ReportScreen
import io.github.sebaseliens.phonedoctor.navigation.TopLevelDestination
import io.github.sebaseliens.phonedoctor.navigation.backStackForTab
import io.github.sebaseliens.phonedoctor.navigation.route
import io.github.sebaseliens.phonedoctor.navigation.selectedTab

/**
 * App shell: three tabs plus a Navigation 3 [NavDisplay].
 *
 * In Navigation 3 the back stack is plain observable state (a list of keys) that we own and mutate;
 * NavDisplay renders its last entry. The decorators give each entry its own saved state and
 * ViewModelStore, so each screen's ViewModel lives exactly as long as its entry. Features never
 * import each other: they report intents through callbacks, and this shell turns them into keys.
 */
private val fullScreenCheckUps: Set<NavKey> = setOf(TouchCheckRoute, CameraCheckRoute, RepairCheckRoute)

@Composable
fun PhoneDoctorApp() {
    val start = TopLevelDestination.HEALTH.key
    val backStack = rememberNavBackStack(start)
    val push: (NavKey) -> Unit = { backStack.add(it) }
    val back: () -> Unit = { backStack.removeLastOrNull() }

    Scaffold(
        bottomBar = {
            // A running check-up is full screen: the tabs would invite a tap mid-measurement.
            if (backStack.lastOrNull() !in fullScreenCheckUps) {
                NavigationBar {
                    val selected = selectedTab(backStack)
                    TopLevelDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = selected == destination,
                            onClick = {
                                val next = backStackForTab(start, destination.key)
                                backStack.clear()
                                backStack.addAll(next)
                            },
                            icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                            label = { Text(stringResource(destination.label)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
            onBack = back,
            entryDecorators =
                listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
            entryProvider =
                entryProvider {
                    entry<DashboardRoute> {
                        DashboardScreen(
                            onOpenPart = { push(PartDetailRoute(it)) },
                            onOpenReport = { push(ReportRoute) },
                            onStartCheckUp = { push(it.route()) },
                        )
                    }
                    entry<PartDetailRoute> { key ->
                        PartDetailScreen(
                            part = key.part,
                            onBack = back,
                            onOpenReport = { push(ReportRoute) },
                            onStartCheckUp = { push(it.route()) },
                        )
                    }
                    entry<ProbesRoute> { ProbesScreen(onStartCheckUp = { push(it.route()) }) }
                    entry<TouchCheckRoute> { TouchCheckScreen(onBack = back, onOpenReport = { push(ReportRoute) }) }
                    entry<CameraCheckRoute> {
                        CameraCheckScreen(
                            onBack = back,
                            onStartRepairCheck = { push(RepairCheckRoute) },
                        )
                    }
                    entry<RepairCheckRoute> { RepairCheckScreen(onBack = back) }
                    entry<BatteryRoute> { BatteryScreen() }
                    entry<ReportRoute> { ReportScreen(onBack = back) }
                },
        )
    }
}
