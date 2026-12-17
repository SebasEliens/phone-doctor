package io.github.sebaseliens.phonedoctor.feature.battery

import android.text.format.DateUtils
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import io.github.sebaseliens.phonedoctor.core.model.ChargeEnd
import io.github.sebaseliens.phonedoctor.core.model.ChargeSession

private const val MINUTES_PER_HOUR = 60
private const val FULL_PERCENT = 100
private val CurveHeight = 160.dp
private val CurveLabelGutter = 36.dp

private val ChargeSession.minutes: Int get() = curve.maxOfOrNull { it.minute } ?: 0

@Composable
private fun sessionDate(session: ChargeSession): String =
    DateUtils.formatDateTime(
        LocalContext.current,
        session.startedAtEpochMillis,
        DateUtils.FORMAT_SHOW_WEEKDAY or DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or
            DateUtils.FORMAT_ABBREV_ALL,
    )

@Composable
private fun durationText(minutes: Int): String =
    if (minutes < MINUTES_PER_HOUR) {
        stringResource(R.string.battery_duration_minutes, minutes)
    } else {
        stringResource(R.string.battery_duration_hours, minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR)
    }

@Composable
private fun endLabel(end: ChargeEnd): String =
    stringResource(
        when (end) {
            ChargeEnd.CAPPED_BY_LIMIT -> R.string.battery_end_capped
            ChargeEnd.UNPLUGGED -> R.string.battery_end_unplugged
            ChargeEnd.FULL -> R.string.battery_end_full
            ChargeEnd.INTERRUPTED -> R.string.battery_end_interrupted
        },
    )

@Composable
private fun endDetail(end: ChargeEnd): String =
    stringResource(
        when (end) {
            ChargeEnd.CAPPED_BY_LIMIT -> R.string.battery_end_capped_detail
            ChargeEnd.UNPLUGGED -> R.string.battery_end_unplugged_detail
            ChargeEnd.FULL -> R.string.battery_end_full_detail
            ChargeEnd.INTERRUPTED -> R.string.battery_end_interrupted_detail
        },
    )

/** A small, non-interactive label for why a charge ended. An interrupted charge stands out. */
@Composable
private fun EndTag(end: ChargeEnd) {
    val colors = MaterialTheme.colorScheme
    val (container, content) =
        when (end) {
            ChargeEnd.CAPPED_BY_LIMIT -> colors.secondaryContainer to colors.onSecondaryContainer
            ChargeEnd.INTERRUPTED -> colors.errorContainer to colors.onErrorContainer
            else -> colors.surfaceContainerHighest to colors.onSurfaceVariant
        }
    Surface(color = container, contentColor = content, shape = RoundedCornerShape(8.dp)) {
        Text(
            endLabel(end),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
internal fun ChargeSessionRow(
    session: ChargeSession,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(sessionDate(session), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(
                    R.string.battery_session_summary,
                    stringResource(R.string.battery_session_range, session.startPercent, session.endPercent),
                    durationText(session.minutes),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
            EndTag(session.end)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChargeSessionSheet(
    session: ChargeSession,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(sessionDate(session), style = MaterialTheme.typography.titleLarge)
                EndTag(session.end)
            }
            Text(
                endDetail(session.end),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ChargeCurve(session)
            KeyValue(
                stringResource(R.string.battery_session_charged),
                stringResource(R.string.battery_session_range, session.startPercent, session.endPercent),
            )
            KeyValue(stringResource(R.string.battery_session_took), durationText(session.minutes))
            KeyValue(
                stringResource(R.string.battery_session_counts_against_port),
                stringResource(if (session.countsAgainstPort) R.string.battery_yes else R.string.battery_no),
            )
            FilledTonalButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text(stringResource(R.string.battery_session_close))
            }
        }
    }
}

@Composable
private fun KeyValue(
    key: String,
    value: String,
) {
    Column {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(key, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
        HorizontalDivider()
    }
}

/** Percent over minutes, 0–100% on the vertical axis. A capped charge shows its stop level dashed. */
@Composable
private fun ChargeCurve(session: ChargeSession) {
    val line = MaterialTheme.colorScheme.primary
    val axis = MaterialTheme.colorScheme.outlineVariant
    val limitColor: Color = MaterialTheme.colorScheme.tertiary
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val measurer = rememberTextMeasurer()
    val totalMinutes = session.minutes.coerceAtLeast(1)
    val topLabel = stringResource(R.string.battery_curve_percent_axis, FULL_PERCENT)
    val bottomLabel = stringResource(R.string.battery_curve_percent_axis, 0)
    val startLabel = durationText(0)
    val endLabel = durationText(session.minutes)
    val description =
        stringResource(R.string.battery_curve_description, session.startPercent, session.endPercent, endLabel)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(CurveHeight)
            .padding(vertical = 8.dp)
            .semantics { contentDescription = description },
    ) {
        val left = CurveLabelGutter.toPx()
        val bottomGutter = labelStyle.fontSize.toPx() * 2
        val plotHeight = size.height - bottomGutter
        val plotWidth = size.width - left

        fun x(minute: Int) = left + plotWidth * minute / totalMinutes

        fun y(percent: Int) = plotHeight * (1 - percent.toFloat() / FULL_PERCENT)

        drawLine(axis, Offset(left, 0f), Offset(left, plotHeight), strokeWidth = 1.dp.toPx())
        drawLine(axis, Offset(left, plotHeight), Offset(size.width, plotHeight), strokeWidth = 1.dp.toPx())
        if (session.end == ChargeEnd.CAPPED_BY_LIMIT) {
            drawLine(
                limitColor,
                Offset(left, y(session.endPercent)),
                Offset(size.width, y(session.endPercent)),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
            )
        }
        val path = Path()
        session.curve.forEachIndexed { index, point ->
            if (index ==
                0
            ) {
                path.moveTo(x(point.minute), y(point.percent))
            } else {
                path.lineTo(x(point.minute), y(point.percent))
            }
        }
        drawPath(path, line, style = Stroke(width = 2.5.dp.toPx()))

        val top = measurer.measure(topLabel, labelStyle)
        drawText(top, topLeft = Offset(left - top.size.width - 4.dp.toPx(), 0f))
        val bottom = measurer.measure(bottomLabel, labelStyle)
        drawText(bottom, topLeft = Offset(left - bottom.size.width - 4.dp.toPx(), plotHeight - bottom.size.height))
        val start = measurer.measure(startLabel, labelStyle)
        drawText(start, topLeft = Offset(left, plotHeight + 4.dp.toPx()))
        val end = measurer.measure(endLabel, labelStyle)
        drawText(end, topLeft = Offset(size.width - end.size.width, plotHeight + 4.dp.toPx()))
    }
}
