package no.uio.ifi.in2000.team4.ui.screens.forecast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.geocoding.models.toAddress
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.ui.components.placesearch.PlaceSearchModal
import no.uio.ifi.in2000.team4.ui.screens.forecast.components.CurrentWeatherCard
import no.uio.ifi.in2000.team4.ui.screens.forecast.components.ForecastCard
import no.uio.ifi.in2000.team4.ui.theme.Typography
import no.uio.ifi.in2000.team4.ui.utils.location.limitedPrecision
import no.uio.ifi.in2000.team4.ui.utils.location.rememberRequestLocation
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun ForecastScreen(
    modifier: Modifier = Modifier,
    viewModel: ForecastScreenViewModel = viewModel()
) {
    var placeSearchActive by remember { mutableStateOf(false) }

    val altitudeUnit = stringResource(R.string.unit_meters_above_sea)
    val requestLocation = rememberRequestLocation {
        if (it != null) {
            val coordinate = it.limitedPrecision(2)
            viewModel.updateLocation(
                name = "${coordinate.latitude}, ${coordinate.longitude} (${coordinate.altitude.roundToInt()} $altitudeUnit)",
                coordinates = it
            )
        }
    }

    val locationState = viewModel.locationState.collectAsStateWithLifecycle()
    val displayName = locationState.value.locationName
        ?: stringResource(R.string.default_location_name)
    val currentWeatherState by viewModel.currentWeather.state.collectAsStateWithLifecycle()
    val forecastState by viewModel.forecast.state.collectAsStateWithLifecycle()

    if (placeSearchActive) {
        PlaceSearchModal(
            onDismissRequest = {
                placeSearchActive = false
            },
            onPlaceSelect = {
                val address = it.toAddress()
                var name = address.line1

                if (name.isEmpty()) {
                    name = address.line2
                }

                viewModel.updateLocation(name, it.coordinates)
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.forecast_title), style = Typography.headlineLarge)

            Row {
                IconButton(onClick = {
                    placeSearchActive = true
                }) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.cd_search_locations)
                    )
                }
                IconButton(onClick = requestLocation) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = stringResource(R.string.cd_my_location)
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        Column {
            when (val result = currentWeatherState) {
                is QueryState.Loading -> CircularProgressIndicator()
                is QueryState.Error -> Text(
                    stringResource(R.string.error_with_message, result.exception.message ?: ""),
                    color = MaterialTheme.colorScheme.error
                )

                is QueryState.Success -> {
                    if (result.data != null) {
                        CurrentWeatherCard(
                            modifier = Modifier.fillMaxWidth(),
                            locationName = displayName,
                            weather = result.data
                        )
                    } else {
                        Text(stringResource(R.string.forecast_nowcast_error, displayName))
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (val result = forecastState) {
                is QueryState.Loading -> item {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                is QueryState.Error -> item {
                    Text(
                        stringResource(R.string.error_with_message, result.exception.message ?: ""),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                is QueryState.Success -> {
                    val grouped = result.data.groupBy { it.time.substring(0, 10) }
                    grouped.forEach { (date, dataPoints) ->
                        item(key = date) {
                            Text(
                                formatDate(date),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 4.dp)
                            )
                        }
                        items(dataPoints, key = { it.time }) { dataPoint ->
                            ForecastCard(dataPoint)
                        }
                    }
                }
            }
        }
    }
}

private fun formatDate(dateStr: String): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE, d MMM")
    return LocalDate.parse(dateStr).format(formatter)
}
