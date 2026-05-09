package no.uio.ifi.in2000.team4.ui.widgets.weather.precipitationNowcast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebaslogen.resaca.hilt.hiltViewModelScoped
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.model.PrecipitationPoint
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import no.uio.ifi.in2000.team4.ui.widgets.WidgetFrame
import java.time.Instant

private const val NOWCAST_WINDOW_MINUTES = 90L
private const val MAX_RATE_FALLBACK = 1.0
private val X_AXIS_LABELS = listOf("0", "15", "30", "45", "60", "75", "90")

/**
 * 90-minute precipitation nowcast chart. Owns its [PrecipitationNowcastViewModel]
 * via [hiltViewModelScoped] keyed by [key] so the same widget on multiple
 * surfaces stays independent.
 */
@Composable
fun PrecipitationNowcastWidget(
    modifier: Modifier = Modifier,
    key: String,
    location: Coordinates,
) {
    val viewModel: PrecipitationNowcastViewModel = hiltViewModelScoped(key)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(location) {
        viewModel.updateLocation(location)
    }

    WidgetFrame(modifier = modifier) {
        PrecipitationNowcastWidgetContent(points = uiState.points)
    }
}

@Composable
fun PrecipitationNowcastWidgetContent(
    points: List<PrecipitationPoint>,
    modifier: Modifier = Modifier,
) {
    val now = Instant.now()
    val cutoff = now.plusSeconds(NOWCAST_WINDOW_MINUTES * 60)
    val window = points
        .filter { !it.time.isBefore(now.minusSeconds(60)) && !it.time.isAfter(cutoff) }
        .sortedBy { it.time }

    val maxRate = window.maxOfOrNull { it.rate } ?: 0.0
    val hasRain = maxRate > 0.0

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (hasRain) {
                    stringResource(R.string.home_precipitation_title)
                } else {
                    stringResource(R.string.home_precipitation_no_rain)
                },
                modifier = Modifier.weight(1f),
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppTheme.weather.onCard,
                ),
            )
            if (hasRain) {
                Text(
                    text = stringResource(R.string.home_precipitation_peak, maxRate),
                    style = TextStyle(
                        fontSize = 13.sp,
                        color = AppTheme.weather.onCardMuted,
                    ),
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp),
        ) {
            PrecipitationChart(
                points = window,
                windowStart = now,
                windowEnd = cutoff,
                maxRate = if (maxRate > 0) maxRate else MAX_RATE_FALLBACK,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            X_AXIS_LABELS.forEachIndexed { index, label ->
                val text = when (index) {
                    0 -> stringResource(R.string.home_precipitation_now)
                    X_AXIS_LABELS.lastIndex -> stringResource(R.string.home_precipitation_90min)
                    else -> label
                }
                Text(
                    text = text,
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = AppTheme.weather.onCardMuted,
                    ),
                )
            }
        }
    }
}

@Composable
private fun PrecipitationChart(
    points: List<PrecipitationPoint>,
    windowStart: Instant,
    windowEnd: Instant,
    maxRate: Double,
    modifier: Modifier = Modifier,
) {
    val fillColor = AppTheme.weather.precipitationFill
    val gridColor = AppTheme.weather.divider

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawLine(
            color = gridColor,
            start = Offset(0f, h),
            end = Offset(w, h),
            strokeWidth = 1f,
        )

        if (points.isEmpty()) return@Canvas

        val totalSeconds = (windowEnd.epochSecond - windowStart.epochSecond)
            .coerceAtLeast(1L)
            .toFloat()

        val mapped = points.map { point ->
            val elapsed = (point.time.epochSecond - windowStart.epochSecond)
                .coerceAtLeast(0L)
                .toFloat()
            val x = (elapsed / totalSeconds).coerceIn(0f, 1f) * w
            val ratio = (point.rate / maxRate).coerceIn(0.0, 1.0).toFloat()
            val y = h - (ratio * (h - 4f))
            Offset(x, y)
        }

        if (mapped.size < 2) return@Canvas

        val area = Path().apply {
            moveTo(mapped.first().x, h)
            lineTo(mapped.first().x, mapped.first().y)
            for (i in 1 until mapped.size) {
                val prev = mapped[i - 1]
                val cur = mapped[i]
                val midX = (prev.x + cur.x) / 2f
                cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
            }
            lineTo(mapped.last().x, h)
            close()
        }

        val stroke = Path().apply {
            moveTo(mapped.first().x, mapped.first().y)
            for (i in 1 until mapped.size) {
                val prev = mapped[i - 1]
                val cur = mapped[i]
                val midX = (prev.x + cur.x) / 2f
                cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
            }
        }

        drawPath(path = area, color = fillColor.copy(alpha = 0.7f))
        drawPath(
            path = stroke,
            color = fillColor,
            style = Stroke(width = 2.5f, cap = StrokeCap.Round),
        )
    }
}
