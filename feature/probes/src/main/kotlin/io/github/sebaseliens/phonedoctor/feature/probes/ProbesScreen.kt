package io.github.sebaseliens.phonedoctor.feature.probes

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
fun ProbesScreen(
    modifier: Modifier = Modifier,
    viewModel: ProbesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProbesContent(uiState = uiState, modifier = modifier)
}

@Composable
internal fun ProbesContent(
    uiState: ProbesUiState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.probes_title), style = MaterialTheme.typography.headlineMedium)
        when (uiState) {
            ProbesUiState.NoData -> Text(stringResource(R.string.probes_placeholder))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProbesContentPreview() {
    MaterialTheme { ProbesContent(uiState = ProbesUiState.NoData) }
}
