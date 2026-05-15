package no.uio.ifi.in2000.team4.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sebaslogen.resaca.hilt.hiltViewModelScoped
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@Composable
fun CurrentWeatherHeader(
    modifier: Modifier = Modifier,
    key: String,
) {
    val viewModel: CurrentWeatherViewModel = hiltViewModelScoped(key)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CurrentWeatherHeaderContent(
        modifier = modifier,
        temperature = uiState.currentTemp,
        weatherSymbol = uiState.weatherSymbol,
        highTemp = uiState.highTemp,
        lowTemp = uiState.lowTemp,
    )
}

@Composable
fun CurrentWeatherHeaderContent(
    modifier: Modifier = Modifier,
    temperature: Int?,
    weatherSymbol: WeatherSymbolCode?,
    highTemp: Int?,
    lowTemp: Int?,
) {
    val description = if (temperature != null && weatherSymbol != null) {
        stringResource(
            R.string.cd_hourly_now,
            temperature,
            stringResource(weatherSymbol.displayNameRes()),
        )
    } else {
        null
    }

    Box(
        modifier = Modifier.clearAndSetSemantics {
            if (description != null) contentDescription = description
        }
    ) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if(temperature == null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppTheme.weather.cardBackground)
                        .width(125.dp)
                        .height(150.dp)
                )

                Spacer(Modifier.height(20.dp))
            } else {
                Text(
                    text = stringResource(
                        R.string.format_temperature_degrees,
                        temperature.toFloat()
                    ),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 128.sp,
                        letterSpacing = 4.sp
                    ),
                    color = AppTheme.weather.onCard
                )

            }

            if(weatherSymbol == null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppTheme.weather.cardBackground)
                        .width(200.dp)
                        .height(45.dp)
                )
                return
            }


            Text(
                text = stringResource(weatherSymbol.displayNameRes()),
                style = MaterialTheme.typography.titleLarge,
                color = AppTheme.weather.onCard
            )

            if (highTemp != null && lowTemp != null) {
                Text(
                    text = stringResource(R.string.home_high_low, highTemp, lowTemp),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp),
                    color = AppTheme.weather.onCard
                )
            }
        }
    }
}
