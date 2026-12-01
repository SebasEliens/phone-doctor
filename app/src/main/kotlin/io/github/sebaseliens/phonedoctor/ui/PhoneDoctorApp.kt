package io.github.sebaseliens.phonedoctor.ui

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
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.sebaseliens.phonedoctor.feature.battery.BatteryRoute
import io.github.sebaseliens.phonedoctor.feature.battery.BatteryScreen
import io.github.sebaseliens.phonedoctor.feature.dashboard.DashboardRoute
import io.github.sebaseliens.phonedoctor.feature.dashboard.DashboardScreen
import io.github.sebaseliens.phonedoctor.feature.probes.ProbesRoute
import io.github.sebaseliens.phonedoctor.feature.probes.ProbesScreen
import io.github.sebaseliens.phonedoctor.feature.report.ReportRoute
import io.github.sebaseliens.phonedoctor.feature.report.ReportScreen
import io.github.sebaseliens.phonedoctor.navigation.TopLevelDestination
import io.github.sebaseliens.phonedoctor.navigation.backStackForTab

/**
 * App shell: bottom navigation plus a Navigation 3 [NavDisplay].
 *
 * In Navigation 3 the back stack is plain observable state (a list of keys) that we own and mutate;
 * NavDisplay renders its last entry. The decorators give each entry its own saved state and
 * ViewModelStore, so each screen's ViewModel lives exactly as long as its entry.
 */
@Composable
fun PhoneDoctorApp() {
    val start = TopLevelDestination.DASHBOARD.key
    val backStack = rememberNavBackStack(start)

    Scaffold(
        bottomBar = {
            NavigationBar {
                TopLevelDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = backStack.lastOrNull() == destination.key,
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
        },
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.padding(innerPadding),
            onBack = { backStack.removeLastOrNull() },
            entryDecorators =
                listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
            entryProvider =
                entryProvider {
                    entry<DashboardRoute> { DashboardScreen() }
                    entry<BatteryRoute> { BatteryScreen() }
                    entry<ProbesRoute> { ProbesScreen() }
                    entry<ReportRoute> { ReportScreen() }
                },
        )
    }
}
