package io.github.sebaseliens.phonedoctor.feature.battery

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.sebaseliens.phonedoctor.core.model.CapacityEstimate
import io.github.sebaseliens.phonedoctor.core.model.ChargeEnd
import io.github.sebaseliens.phonedoctor.core.model.ChargePoint
import io.github.sebaseliens.phonedoctor.core.model.ChargeSession

private const val PREVIEW_EPOCH_MILLIS = 1_797_400_000_000L

private fun previewSession(
    id: Long,
    start: Int,
    end: Int,
    how: ChargeEnd,
) = ChargeSession(
    id = id,
    startedAtEpochMillis = PREVIEW_EPOCH_MILLIS - id * 86_400_000L,
    startPercent = start,
    endPercent = end,
    end = how,
    curve = listOf(ChargePoint(0, start), ChargePoint(30, (start + end) / 2), ChargePoint(55, end)),
)

private val previewLogged =
    BatteryUiState.Logged(
        daysLogged = 13,
        capacity = CapacityEstimate(3720, 4360, 4300, 215, 9, 40),
        chargeLimit = ChargeLimitUi(levelPercent = 80, stoppedAtLevel = 6, totalSessions = 9, userSetLimit = null),
        sessions =
            listOf(
                previewSession(1, 34, 80, ChargeEnd.CAPPED_BY_LIMIT),
                previewSession(2, 22, 64, ChargeEnd.UNPLUGGED),
                previewSession(3, 29, 100, ChargeEnd.FULL),
                previewSession(4, 41, 57, ChargeEnd.INTERRUPTED),
            ),
        openSession = null,
    )

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun BatteryAfterThreeWeeksPreview() {
    MaterialTheme { BatteryContent(previewLogged, {}, {}, {}) }
}

@Preview(showBackground = true)
@Composable
private fun BatteryAnsweredPreview() {
    MaterialTheme {
        BatteryContent(
            previewLogged.copy(chargeLimit = previewLogged.chargeLimit?.copy(userSetLimit = false)),
            {},
            {},
            {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BatteryFirstLaunchPreview() {
    MaterialTheme { BatteryContent(BatteryUiState.Learning(0, 5), {}, {}, {}) }
}

@Preview(showBackground = true)
@Composable
private fun ChargeSessionRowPreview() {
    MaterialTheme { ChargeSessionRow(previewLogged.sessions.first(), onClick = {}) }
}
