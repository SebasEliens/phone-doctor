package io.github.sebaseliens.phonedoctor.feature.battery

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import io.github.sebaseliens.phonedoctor.core.model.CapacityEstimate
import java.text.NumberFormat
import io.github.sebaseliens.phonedoctor.core.ui.R as CoreUiR

private const val AXIS_MARGIN_MAH = 200
private const val AXIS_STEP_MAH = 100
private const val BAND_ALPHA = 0.25f
private val AxisHeight = 72.dp
private val BandHeight = 20.dp

/** Capacity as a credible range against the design capacity; never a single bare number. */
@Composable
internal fun CapacityCard(
    capacity: CapacityEstimate?,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.battery_capacity_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (capacity == null || capacity.needsMoreData) {
                    SuggestionChip(onClick = {}, enabled = false, label = {
                        Text(stringResource(CoreUiR.string.likelihood_needs_more_data))
                    })
                }
            }
            if (capacity == null) {
                Text(stringResource(R.string.battery_capacity_pending), style = MaterialTheme.typography.bodyMedium)
            } else {
                CapacityEstimateBody(capacity)
            }
        }
    }
}

@Composable
private fun CapacityEstimateBody(capacity: CapacityEstimate) {
    val format = NumberFormat.getIntegerInstance()
    Text(
        stringResource(
            R.string.battery_capacity_range,
            format.format(capacity.lowMah),
            format.format(capacity.highMah),
        ),
        style = MaterialTheme.typography.headlineSmall,
    )
    Text(
        stringResource(R.string.battery_capacity_design, format.format(capacity.designMah)),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    CapacityAxis(capacity, format)
    Text(
        if (capacity.needsMoreData) {
            stringResource(
                R.string.battery_capacity_width_needs_more,
                format.format(capacity.widthMah),
                format.format(capacity.usefulWidthMah),
            )
        } else {
            stringResource(R.string.battery_capacity_width_useful, format.format(capacity.widthMah))
        },
        style = MaterialTheme.typography.bodyMedium,
    )
    if (capacity.needsMoreData) {
        Text(
            stringResource(R.string.battery_capacity_progress, capacity.sessionsUsed, capacity.sessionsNeeded),
            style = MaterialTheme.typography.bodySmall,
        )
        LinearProgressIndicator(
            progress = { (capacity.sessionsUsed.toFloat() / capacity.sessionsNeeded).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(R.string.battery_capacity_nothing_to_do),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** A mAh axis with the credible range as a band and the design capacity as a dashed tick. */
@Composable
private fun CapacityAxis(
    capacity: CapacityEstimate,
    format: NumberFormat,
) {
    val axisMin = (minOf(capacity.lowMah, capacity.designMah) - AXIS_MARGIN_MAH) / AXIS_STEP_MAH * AXIS_STEP_MAH
    val axisMax =
        (maxOf(capacity.highMah, capacity.designMah) + AXIS_MARGIN_MAH + AXIS_STEP_MAH - 1) / AXIS_STEP_MAH *
            AXIS_STEP_MAH
    val band = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.outlineVariant
    val tick = MaterialTheme.colorScheme.onSurface
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val measurer = rememberTextMeasurer()
    val designLabel = stringResource(R.string.battery_capacity_design_label, format.format(capacity.designMah))
    val description =
        stringResource(
            R.string.battery_capacity_axis_description,
            format.format(capacity.lowMah),
            format.format(capacity.highMah),
            format.format(capacity.designMah),
        )
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(AxisHeight)
            .semantics { contentDescription = description },
    ) {
        fun x(mah: Int) = size.width * (mah - axisMin) / (axisMax - axisMin)
        val bandTop = size.height / 2 - BandHeight.toPx() / 2
        val axisY = bandTop + BandHeight.toPx()
        drawLine(track, Offset(0f, axisY), Offset(size.width, axisY), strokeWidth = 1.dp.toPx())
        val radius = CornerRadius(4.dp.toPx())
        drawRoundRect(
            band.copy(alpha = BAND_ALPHA),
            Offset(x(capacity.lowMah), bandTop),
            Size(x(capacity.highMah) - x(capacity.lowMah), BandHeight.toPx()),
            radius,
        )
        drawRoundRect(
            band,
            Offset(x(capacity.lowMah), bandTop),
            Size(x(capacity.highMah) - x(capacity.lowMah), BandHeight.toPx()),
            radius,
            style = Stroke(1.5.dp.toPx()),
        )
        val designX = x(capacity.designMah)
        drawLine(
            tick,
            Offset(designX, bandTop - 6.dp.toPx()),
            Offset(designX, axisY + 4.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())),
        )
        val design = measurer.measure(designLabel, labelStyle)
        drawText(
            design,
            topLeft =
                Offset(
                    (designX - design.size.width / 2).coerceIn(0f, size.width - design.size.width),
                    bandTop - 8.dp.toPx() - design.size.height,
                ),
        )
        val low = measurer.measure(format.format(capacity.lowMah), labelStyle)
        drawText(
            low,
            topLeft = Offset((x(capacity.lowMah) - low.size.width / 2).coerceAtLeast(0f), axisY + 4.dp.toPx()),
        )
        val high = measurer.measure(format.format(capacity.highMah), labelStyle)
        drawText(
            high,
            topLeft =
                Offset(
                    (x(capacity.highMah) - high.size.width / 2).coerceAtMost(size.width - high.size.width),
                    axisY + 4.dp.toPx(),
                ),
        )
    }
}

/** FC-001: asks whether the user set a charge limit; collapses to a one-line confirmation once answered. */
@Composable
internal fun ChargeLimitCard(
    limit: ChargeLimitUi,
    onAnswer: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            when (limit.userSetLimit) {
                null -> {
                    Text(
                        stringResource(R.string.battery_limit_title, limit.levelPercent),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        pluralStringResource(
                            R.plurals.battery_limit_body,
                            limit.totalSessions,
                            limit.stoppedAtLevel,
                            limit.totalSessions,
                            limit.levelPercent,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { onAnswer(true) },
                        ) { Text(stringResource(R.string.battery_limit_yes)) }
                        TextButton(onClick = { onAnswer(false) }) { Text(stringResource(R.string.battery_limit_no)) }
                    }
                }

                true -> {
                    Text(
                        stringResource(R.string.battery_limit_answered_yes, limit.levelPercent),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                false -> {
                    Text(
                        stringResource(R.string.battery_limit_answered_no, limit.levelPercent),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}
