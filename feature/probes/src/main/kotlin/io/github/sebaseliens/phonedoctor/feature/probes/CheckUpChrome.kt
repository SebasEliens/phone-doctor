package io.github.sebaseliens.phonedoctor.feature.probes

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.sebaseliens.phonedoctor.core.ui.R as CoreUiR

/** Top bar of a check-up: a close or back icon and a title. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CheckUpTopBar(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int = R.drawable.ic_close,
) {
    TopAppBar(
        title = { Text(title) },
        modifier = modifier,
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(
                    painterResource(icon),
                    contentDescription =
                        stringResource(
                            if (icon ==
                                R.drawable.ic_close
                            ) {
                                R.string.checkup_close
                            } else {
                                R.string.checkup_back
                            },
                        ),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )
}

/**
 * Leaving a running check-up asks first; leaving one that is not running does not. Handles the
 * system back gesture too. Returns the action for the close button.
 */
@Composable
internal fun rememberQuitGuard(
    running: Boolean,
    onQuit: () -> Unit,
): () -> Unit {
    var asking by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = running) { asking = true }
    if (asking && running) {
        AlertDialog(
            onDismissRequest = { asking = false },
            title = { Text(stringResource(R.string.checkup_quit_title)) },
            text = { Text(stringResource(R.string.checkup_quit_text)) },
            confirmButton = {
                TextButton(onClick = {
                    asking = false
                    onQuit()
                }) { Text(stringResource(R.string.checkup_quit_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { asking = false }) { Text(stringResource(R.string.checkup_quit_dismiss)) }
            },
        )
    }
    return { if (running) asking = true else onQuit() }
}

/** The dark theme of a running check-up, in the phone's dynamic colours. */
@Composable
internal fun DarkCheckUpTheme(content: @Composable () -> Unit) {
    val scheme =
        if (LocalInspectionMode.current) darkColorScheme() else dynamicDarkColorScheme(LocalContext.current)
    MaterialTheme(colorScheme = scheme, typography = MaterialTheme.typography, content = content)
}

/** The quiet, once-per-result reminder that these numbers are not measured. */
@Composable
internal fun SampleDataNotice(modifier: Modifier = Modifier) {
    Text(
        stringResource(CoreUiR.string.sample_data_notice),
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** A row of segments: done, current, to come. [current] is 0-based. */
@Composable
internal fun StepSegments(
    count: Int,
    current: Int,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(count) { index ->
            val color =
                when {
                    index < current -> MaterialTheme.colorScheme.primary
                    index == current -> MaterialTheme.colorScheme.primary.copy(alpha = CURRENT_ALPHA)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color),
            )
        }
    }
}

private const val CURRENT_ALPHA = 0.6f
