package no.uio.ifi.in2000.team4.ui.screens.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.ui.theme.AppTheme

@Composable
fun CurrentWeatherHeader(
    temperature: Int?,
    weatherSymbol: WeatherSymbolCode?,
    highTemp: Int?,
    lowTemp: Int?
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = temperature?.let {
                stringResource(
                    R.string.format_temperature_degrees,
                    temperature.toFloat()
                )
            } ?: "--°",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 128.sp,
                letterSpacing = 4.sp
            ),
            color = AppTheme.weather.onCard
        )

        if (weatherSymbol != null) {
            Text(
                text = stringResource(weatherSymbol.displayNameRes()),
                style = MaterialTheme.typography.titleLarge,
                color = AppTheme.weather.onCard
            )
        }

        if (highTemp != null && lowTemp != null) {
            Text(
                text = stringResource(R.string.home_high_low, highTemp, lowTemp),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp),
                color = AppTheme.weather.onCard
            )
        }
    }
}
