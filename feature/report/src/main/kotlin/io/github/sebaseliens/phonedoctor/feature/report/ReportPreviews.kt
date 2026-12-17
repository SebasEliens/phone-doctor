package io.github.sebaseliens.phonedoctor.feature.report

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.sebaseliens.phonedoctor.core.data.SampleScenario
import io.github.sebaseliens.phonedoctor.core.data.sample.SamplePhoneHealthRepository

private fun reportState(scenario: SampleScenario): ReportUiState {
    val repository = SamplePhoneHealthRepository().apply { setScenario(scenario) }
    val health = repository.health.value
    return ReportUiState(
        deviceName = repository.profile.name,
        ranked = health.ranked.map { RankedPart(it, repository.profile.partLinks[it.part]) },
        notRanked = health.notRanked,
    )
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun ReportAfterThreeWeeksPreview() {
    MaterialTheme { ReportContent(reportState(SampleScenario.AFTER_THREE_WEEKS), onBack = {}) }
}

@Preview(showBackground = true)
@Composable
private fun ReportFirstLaunchPreview() {
    MaterialTheme { ReportContent(reportState(SampleScenario.FIRST_LAUNCH), onBack = {}) }
}
