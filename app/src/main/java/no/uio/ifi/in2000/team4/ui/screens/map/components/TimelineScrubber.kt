package no.uio.ifi.in2000.team4.ui.screens.map.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScrubber(
    timeLabel: String,
    stepCount: Int,
    currentIndex: Int,
    isPlaying: Boolean,
    onTogglePlayback: () -> Unit,
    onSeek: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (stepCount < 2) return

    val shape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AppTheme.weather.cardBackground.copy(alpha = 0.8f))
            .border(
                width = 1.dp,
                color = AppTheme.weather.onCard.copy(alpha = 0.2f),
                shape = shape,
            )
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onTogglePlayback,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    tint = AppTheme.weather.onCard,
                    contentDescription =
                        if (isPlaying) stringResource(R.string.cd_pause)
                        else stringResource(R.string.cd_play)
                )
            }

            val sliderColors = SliderDefaults.colors(
                thumbColor = AppTheme.weather.precipitationFill,
                activeTrackColor = AppTheme.weather.precipitationFill,
                inactiveTrackColor = AppTheme.weather.onCard.copy(alpha = 0.3F),
                activeTickColor = AppTheme.weather.cardBackground,
                inactiveTickColor = AppTheme.weather.onCardBackground,
            )

            Slider(
                value = currentIndex.toFloat(),
                onValueChange = { onSeek(it.toInt()) },
                valueRange = 0f..(stepCount - 1).toFloat(),
                steps = stepCount - 2,
                modifier = Modifier.weight(1f),
                colors = sliderColors,
                track = { sliderState ->
                    SliderDefaults.Track(
                        sliderState = sliderState,
                        colors = sliderColors,
                        drawStopIndicator = null,
                    )
                },
            )

            Text(
                text = timeLabel,
                color = AppTheme.weather.onCard,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
