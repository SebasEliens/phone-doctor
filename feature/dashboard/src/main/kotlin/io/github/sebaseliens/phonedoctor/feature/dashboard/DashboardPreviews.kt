package io.github.sebaseliens.phonedoctor.feature.dashboard

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.sebaseliens.phonedoctor.core.data.SampleScenario
import io.github.sebaseliens.phonedoctor.core.data.sample.SamplePhoneHealthRepository
import io.github.sebaseliens.phonedoctor.core.model.PartHealth
import io.github.sebaseliens.phonedoctor.core.model.ReplaceablePart
import kotlinx.coroutines.runBlocking

private fun dashboardState(scenario: SampleScenario): DashboardUiState {
    val repository = SamplePhoneHealthRepository().apply { setScenario(scenario) }
    val health = repository.health.value
    return DashboardUiState(repository.profile.name, scenario, health.mostLikelyCause, health.ranked + health.notRanked)
}

private fun detailState(part: ReplaceablePart): PartDetailUiState {
    val repository = SamplePhoneHealthRepository()
    val health =
        repository.health.value.parts
            .first { it.part == part }
    return PartDetailUiState(
        health = health,
        links = repository.profile.partLinks[part],
        touchMap = if (health is PartHealth.Assessed) runBlocking { repository.runTouchCheck() } else null,
    )
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun DashboardAfterThreeWeeksPreview() {
    MaterialTheme {
        DashboardContent(dashboardState(SampleScenario.AFTER_THREE_WEEKS), {}, {}, {}, {})
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun DashboardFirstLaunchPreview() {
    MaterialTheme {
        DashboardContent(dashboardState(SampleScenario.FIRST_LAUNCH), {}, {}, {}, {})
    }
}

@Preview(showBackground = true, heightDp = 1600)
@Composable
private fun DisplayDetailPreview() {
    MaterialTheme { PartDetailContent(detailState(ReplaceablePart.DISPLAY), {}, {}, {}) }
}

@Preview(showBackground = true)
@Composable
private fun CamerasDetailPreview() {
    MaterialTheme { PartDetailContent(detailState(ReplaceablePart.CAMERAS_AND_EARPIECE), {}, {}, {}) }
}
