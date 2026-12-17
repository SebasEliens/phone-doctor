package io.github.sebaseliens.phonedoctor.feature.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.sebaseliens.phonedoctor.core.model.TouchCheckResult

private const val BAND_ALPHA = 0.18f
private const val OUTLINE_DP = 2
private const val DOT_DP = 3
private const val CORNER_DP = 12

/**
 * The touch panel scaled to fit, with the suspect sensor row and column drawn as bands and each
 * ghost touch as a dot. Positions are in panel units, so the map keeps the panel's aspect ratio.
 */
@Composable
internal fun TouchSensorMap(
    result: TouchCheckResult,
    modifier: Modifier = Modifier,
) {
    val outline = MaterialTheme.colorScheme.outline
    val band = MaterialTheme.colorScheme.error
    val dot = MaterialTheme.colorScheme.error
    val description = pluralStringResource(R.plurals.detail_map_description, result.ghosts.size, result.ghosts.size)
    Canvas(
        modifier
            .aspectRatio(result.panelWidth.toFloat() / result.panelHeight)
            .semantics { contentDescription = description },
    ) {
        val scaleX = size.width / result.panelWidth
        val scaleY = size.height / result.panelHeight
        result.rowBand?.let { rows ->
            drawRect(
                band.copy(alpha = BAND_ALPHA),
                topLeft = Offset(0f, rows.first * scaleY),
                size = Size(size.width, (rows.last - rows.first) * scaleY),
            )
        }
        result.columnBand?.let { columns ->
            drawRect(
                band.copy(alpha = BAND_ALPHA),
                topLeft = Offset(columns.first * scaleX, 0f),
                size = Size((columns.last - columns.first) * scaleX, size.height),
            )
        }
        val radius = DOT_DP.dp.toPx()
        result.ghosts.forEach { ghost ->
            drawCircle(dot, radius = radius, center = Offset(ghost.x * scaleX, ghost.y * scaleY))
        }
        drawRoundRect(
            outline,
            cornerRadius = CornerRadius(CORNER_DP.dp.toPx()),
            style = Stroke(width = OUTLINE_DP.dp.toPx()),
        )
    }
}
