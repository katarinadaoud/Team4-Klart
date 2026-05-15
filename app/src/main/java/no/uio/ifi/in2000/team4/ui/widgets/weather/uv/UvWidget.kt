package no.uio.ifi.in2000.team4.ui.widgets.weather.uv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebaslogen.resaca.hilt.hiltViewModelScoped
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.uv.models.UvMeasurement
import no.uio.ifi.in2000.team4.ui.theme.AppTheme
import no.uio.ifi.in2000.team4.ui.widgets.WidgetFrame

private const val UV_SCALE_MAX = 11.0

private val UvGradientColors = listOf(
    Color(0xFF00FFAA),
    Color(0xFFF7FF00),
    Color(0xFFFF9500),
    Color(0xFFFF0059),
    Color(0xFFFF00FB),
)

@Composable
fun UvWidget(
    modifier: Modifier = Modifier,
    key: String,
) {
    val viewModel: UvWidgetViewModel = hiltViewModelScoped(key)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WidgetFrame(modifier = modifier) {
        UvWidgetContent(measurementState = uiState.query)
    }
}

@Composable
fun UvWidgetContent(
    measurementState: QueryState<UvMeasurement?>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true, {}),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.klart_partlycloudy),
                    contentDescription = null,
                    tint = AppTheme.weather.onCardMuted,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = stringResource(R.string.home_uv_index),
                    style = MaterialTheme.typography.labelMedium,
                    color = AppTheme.weather.onCardMuted,
                )
            }

            when (val result = measurementState) {
                is QueryState.Success -> {
                    if(result.data == null) {
                        return
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics(mergeDescendants = true, {}),
                        verticalArrangement = Arrangement.spacedBy(-8.dp),
                    ) {
                        Text(
                            text = "%.1f".format(result.data.uvi),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 64.sp,
                                letterSpacing = 3.sp,
                            ),
                            color = AppTheme.weather.onCard,
                        )
                        Text(
                            text = stringResource(result.data.level.labelRes),
                            style = MaterialTheme.typography.titleMedium,
                            color = AppTheme.weather.onCard,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
                is QueryState.Error -> Text(
                    stringResource(R.string.error_with_message, result.exception.message ?: ""),
                    color = MaterialTheme.colorScheme.error
                )
                is QueryState.Loading -> Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppTheme.weather.onCardBackground)
                        .fillMaxWidth()
                        .height(80.dp)
                )
            }
        }

        val uvi = if(measurementState is QueryState.Success)
            measurementState.data?.uvi ?: 0.0 else 0.0

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            UvIntensityBar(uvi = uvi)
        }
    }
}

@Composable
private fun UvIntensityBar(
    uvi: Double,
    modifier: Modifier = Modifier,
) {
    val fraction = (uvi / UV_SCALE_MAX).coerceIn(0.0, 1.0).toFloat()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(AppTheme.weather.onCardBackground),
    ) {
        val totalWidth = maxWidth
        val totalWidthPx = with(LocalDensity.current) { totalWidth.toPx() }

        Box(
            modifier = Modifier
                .width(totalWidth * fraction)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        colors = UvGradientColors,
                        startX = 0f,
                        endX = totalWidthPx,
                    )
                ),
        )
    }
}
