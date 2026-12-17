package io.github.sebaseliens.phonedoctor.feature.probes

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.sebaseliens.phonedoctor.core.model.CheckUpKind

/**
 * The Check-ups tab: a fixed list of guided check-ups. It has no state of its own yet, so it has
 * no ViewModel; the last result per check-up joins it once results are stored.
 */
@Composable
fun ProbesScreen(
    onStartCheckUp: (CheckUpKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    ProbesContent(onStartCheckUp = onStartCheckUp, modifier = modifier)
}

@Composable
internal fun ProbesContent(
    onStartCheckUp: (CheckUpKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.checkups_title), style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(R.string.checkups_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CheckUpCard(
            R.string.checkup_touch_name,
            R.string.checkup_touch_summary,
        ) { onStartCheckUp(CheckUpKind.TOUCH_SCREEN) }
        CheckUpCard(
            R.string.checkup_camera_name,
            R.string.checkup_camera_summary,
        ) { onStartCheckUp(CheckUpKind.CAMERAS) }
        Text(
            stringResource(R.string.checkups_section_repairs),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        CheckUpCard(
            R.string.checkup_repair_name,
            R.string.checkup_repair_summary,
        ) { onStartCheckUp(CheckUpKind.REPAIR_CHECK) }
    }
}

@Composable
private fun CheckUpCard(
    @StringRes name: Int,
    @StringRes summary: Int,
    onStart: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(name), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(summary),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilledTonalButton(onClick = onStart, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.checkup_start))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProbesContentPreview() {
    MaterialTheme { ProbesContent(onStartCheckUp = {}) }
}
