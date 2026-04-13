package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.R
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import org.maplibre.android.geometry.LatLng
import java.time.Duration
import java.time.Instant
import java.time.ZoneId


data class DayForecastUiState(
    val referenceTime: Instant = Instant.now(),
    val location: LatLng = LatLng(0.0, 0.0),
    val forecast: QueryState<List<WeatherDataPoint>> = QueryState.Loading
)

class DayForecastWidgetViewModel : ViewModel() {
    private val weatherRepository = WeatherRepository()

    private val _uiState = MutableStateFlow(DayForecastUiState())
    val uiState = _uiState.asStateFlow()

    val forecast =
        Query(
            function = { weatherRepository.getLocationForecast(_uiState.value.location) },
            viewModelScope
        )

    init {
        viewModelScope.launch {
            forecast.state.collect { queryState ->
                _uiState.update { it.copy(forecast = queryState) }
            }
        }
    }

    fun updateLocation(location: LatLng) {
        _uiState.update { it.copy(location = location) }
        forecast.refetch()
    }

    fun updateReferenceTime(time: Instant) {
        _uiState.update { it.copy(referenceTime = time) }
        forecast.refetch()
    }
}

class DayForecastWidget : Widget {
    override val name = "24 Hour Forecast"
    override val id = "forecast.day"
    override val size = WidgetSize.TwoByOne

    @Composable
    override fun Content(
        modifier: Modifier,
        location: LatLng,
        referenceTime: Instant,

        ) {
        View(modifier, location, referenceTime)
    }

    @Composable
    fun View(
        modifier: Modifier,
        location: LatLng,
        referenceTime: Instant,
        viewModel: DayForecastWidgetViewModel = viewModel()
    ) {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(location) {
            viewModel.updateLocation(location)
        }

        LaunchedEffect(referenceTime) {
            viewModel.updateReferenceTime(referenceTime)
        }

        Box(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp)
        ) {
            when (val result = uiState.forecast) {
                is QueryState.Loading -> {
                    Text("Loading")
                }

                is QueryState.Error -> Text(
                    stringResource(R.string.error_with_message, result.exception.message ?: ""),
                    color = MaterialTheme.colorScheme.error
                )

                is QueryState.Success -> {
                    val next24Hours = result.data.filter {
                        Instant.parse(it.time)
                            .isBefore(uiState.referenceTime.plus(Duration.ofHours(24)))
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        itemsIndexed(next24Hours) { index, dataPoint ->
                            val time = Instant.parse(dataPoint.time).atZone(ZoneId.systemDefault())

                            val hour =
                                if (index == 0) stringResource(R.string.now) else time.hour.toString()

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(hour)
                                Text(
                                    stringResource(
                                        dataPoint.weatherSymbol?.displayNameRes()
                                            ?: R.string.weather_symbol_unknown
                                    )
                                )
                                Text(
                                    stringResource(
                                        R.string.format_temperature_celsius,
                                        dataPoint.temperature
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun detail(location: LatLng, referenceTime: Instant): DetailConfig {
        return DetailConfig.None
    }
}