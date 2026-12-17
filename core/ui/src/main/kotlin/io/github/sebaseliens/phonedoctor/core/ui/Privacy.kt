package io.github.sebaseliens.phonedoctor.core.ui

import androidx.compose.material3.AssistChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

/** Quiet reminder that nothing leaves the phone. Shown in top bars. */
@Composable
fun OnThisPhoneChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AssistChip(onClick = onClick, label = { Text(stringResource(R.string.on_this_phone)) }, modifier = modifier)
}
