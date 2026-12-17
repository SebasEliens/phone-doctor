package io.github.sebaseliens.phonedoctor.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.sebaseliens.phonedoctor.core.model.Likelihood
import io.github.sebaseliens.phonedoctor.core.model.LikelihoodWord

@Composable
fun likelihoodWord(likelihood: Likelihood): String =
    stringResource(
        when (likelihood.word) {
            LikelihoodWord.UNLIKELY -> R.string.likelihood_unlikely
            LikelihoodWord.POSSIBLE -> R.string.likelihood_possible
            LikelihoodWord.LIKELY -> R.string.likelihood_likely
            LikelihoodWord.NEEDS_MORE_DATA -> R.string.likelihood_needs_more_data
        },
    )

/** The colour of a verdict, used for its band and its chip. */
@Composable
fun likelihoodColor(likelihood: Likelihood): Color =
    when (likelihood.word) {
        LikelihoodWord.LIKELY -> MaterialTheme.colorScheme.error
        LikelihoodWord.POSSIBLE -> MaterialTheme.colorScheme.tertiary
        LikelihoodWord.UNLIKELY -> MaterialTheme.colorScheme.primary
        LikelihoodWord.NEEDS_MORE_DATA -> MaterialTheme.colorScheme.outline
    }

/**
 * A 0–100% track with the credible range drawn as a band. A range too wide to act on is striped,
 * so "not enough evidence" never looks like a verdict.
 */
@Composable
fun LikelihoodBar(
    likelihood: Likelihood,
    modifier: Modifier = Modifier,
) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val band = likelihoodColor(likelihood)
    val striped = likelihood.word == LikelihoodWord.NEEDS_MORE_DATA
    val description =
        stringResource(R.string.likelihood_bar_description, likelihoodWord(likelihood), likelihood.percentRange())
    Canvas(
        modifier
            .fillMaxWidth()
            .height(10.dp)
            .semantics { contentDescription = description },
    ) {
        val radius = CornerRadius(size.height / 2)
        drawRoundRect(track, cornerRadius = radius)
        val left = (likelihood.low * size.width).toFloat()
        val width = maxOf((likelihood.width * size.width).toFloat(), size.height)
        if (striped) {
            clipRect(left, 0f, left + width, size.height) {
                val step = size.height
                var x = left - size.height
                while (x < left + width) {
                    drawLine(band, Offset(x, size.height), Offset(x + size.height, 0f), strokeWidth = step / 2)
                    x += step
                }
            }
        } else {
            drawRoundRect(band, topLeft = Offset(left, 0f), size = Size(width, size.height), cornerRadius = radius)
        }
    }
}

/** The verdict as a word plus its percentage range, e.g. "Likely · 65–90%". */
@Composable
fun LikelihoodChip(
    likelihood: Likelihood,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    AssistChip(
        onClick = onClick,
        label = { Text("${likelihoodWord(likelihood)} · ${likelihood.percentRange()}") },
        modifier = modifier,
        colors = AssistChipDefaults.assistChipColors(labelColor = likelihoodColor(likelihood)),
    )
}
