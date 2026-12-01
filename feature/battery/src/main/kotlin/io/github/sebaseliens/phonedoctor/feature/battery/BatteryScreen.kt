package io.github.sebaseliens.phonedoctor.feature.battery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun BatteryScreen(
    modifier: Modifier = Modifier,
    viewModel: BatteryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BatteryContent(uiState = uiState, modifier = modifier)
}

@Composable
internal fun BatteryContent(
    uiState: BatteryUiState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.battery_title), style = MaterialTheme.typography.headlineMedium)
        when (uiState) {
            BatteryUiState.NoData -> Text(stringResource(R.string.battery_placeholder))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BatteryContentPreview() {
    MaterialTheme { BatteryContent(uiState = BatteryUiState.NoData) }
}
