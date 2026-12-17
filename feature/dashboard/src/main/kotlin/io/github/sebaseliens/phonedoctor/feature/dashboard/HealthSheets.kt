package io.github.sebaseliens.phonedoctor.feature.dashboard

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.sebaseliens.phonedoctor.core.model.Likelihood
import io.github.sebaseliens.phonedoctor.core.ui.LikelihoodBar
import io.github.sebaseliens.phonedoctor.core.ui.LikelihoodChip
import kotlinx.coroutines.launch

// Example ranges for the "How sure" sheet, one per kind of band.
private val ExampleLikely = Likelihood(low = 0.65, high = 0.90)
private val ExampleNeedsMoreData = Likelihood(low = 0.10, high = 0.70)
private val ExampleUnlikely = Likelihood(low = 0.05, high = 0.15)

/** Explains the likelihood bar, its band, the striped band, and that ranges stay on this phone. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CertaintySheet(onDismiss: () -> Unit) {
    InfoSheet(
        onDismiss = onDismiss,
        title = stringResource(R.string.certainty_title),
        doneLabel = R.string.certainty_done,
    ) {
        Text(stringResource(R.string.certainty_intro), style = MaterialTheme.typography.bodyMedium)
        CertaintyExample(ExampleLikely, stringResource(R.string.certainty_likely))
        CertaintyExample(ExampleNeedsMoreData, stringResource(R.string.certainty_needs_more_data))
        CertaintyExample(ExampleUnlikely, stringResource(R.string.certainty_unlikely))
        Text(stringResource(R.string.certainty_words), style = MaterialTheme.typography.bodySmall)
        Text(stringResource(R.string.certainty_on_this_phone), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun CertaintyExample(
    likelihood: Likelihood,
    explanation: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LikelihoodBar(likelihood, Modifier.weight(1f).padding(end = 12.dp))
            LikelihoodChip(likelihood)
        }
        Text(explanation, style = MaterialTheme.typography.bodySmall)
    }
}

/** What stays on the phone and what can leave it. */
@Composable
internal fun PrivacySheet(onDismiss: () -> Unit) {
    InfoSheet(
        onDismiss = onDismiss,
        title = stringResource(R.string.privacy_title),
        doneLabel = R.string.privacy_close,
    ) {
        Text(stringResource(R.string.privacy_internet), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.privacy_backup), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.privacy_export), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.privacy_touch), style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InfoSheet(
    onDismiss: () -> Unit,
    title: String,
    @StringRes doneLabel: Int,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )
    val scope = rememberCoroutineScope()
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            content()
            Button(
                onClick = { scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() } },
                modifier = Modifier.align(Alignment.End),
            ) { Text(stringResource(doneLabel)) }
        }
    }
}
