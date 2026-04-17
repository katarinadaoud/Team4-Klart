package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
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
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.theme.spacing
import org.maplibre.android.geometry.LatLng
import java.time.Duration
import java.time.Instant
import java.time.ZoneId


data class DayForecastUiState(
    val referenceTime: Instant = Instant.now(),
    val location: LatLng = LatLng(0.0, 0.0),
    val forecast: QueryState<List<WeatherDataPoint>> = QueryState.Loading,
    val textForecast: QueryState<List<TextForecast>> = QueryState.Loading
)

class DayForecastWidgetViewModel : ViewModel() {
    private val weatherRepository = WeatherRepository()

    private val _uiState = MutableStateFlow(DayForecastUiState())
    val uiState = _uiState.asStateFlow()

    val forecast = Query(
        function = { weatherRepository.getLocationForecast(_uiState.value.location) },
        viewModelScope
    )

    val textForecast = Query(
        function = { weatherRepository.getTextForecast(_uiState.value.location) },
        viewModelScope
    )

    init {
        viewModelScope.launch {
            forecast.state.collect { queryState ->
                _uiState.update { it.copy(forecast = queryState) }
            }
        }

        viewModelScope.launch {
            textForecast.state.collect { queryState ->
                _uiState.update { it.copy(textForecast = queryState) }
            }
        }
    }

    fun updateLocation(location: LatLng) {
        _uiState.update { it.copy(location = location) }
        forecast.refetch()
        textForecast.refetch()
    }

    fun updateReferenceTime(time: Instant) {
        _uiState.update { it.copy(referenceTime = time) }
        forecast.refetch()
        textForecast.refetch()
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

        Surface(
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            when (val result = uiState.forecast) {
                is QueryState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MaterialTheme.spacing.cardPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is QueryState.Error -> {
                    Text(
                        text = stringResource(
                            R.string.error_with_message,
                            result.exception.message ?: ""
                        ),
                        modifier = Modifier.padding(MaterialTheme.spacing.cardPadding),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                is QueryState.Success -> {
                    val next24Hours = result.data.filter {
                        Instant.parse(it.time)
                            .isBefore(uiState.referenceTime.plus(Duration.ofHours(24)))
                    }

                    Column {
                        LazyRow(
                            contentPadding = PaddingValues(MaterialTheme.spacing.cardPadding),
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.cardGap)
                        ) {
                            itemsIndexed(next24Hours) { index, dataPoint ->
                                val time = Instant.parse(dataPoint.time)
                                    .atZone(ZoneId.systemDefault())

                                val hour = if (index == 0) {
                                    stringResource(R.string.now)
                                } else {
                                    time.hour.toString()
                                }

                                HourCell(
                                    hour = hour,
                                    temperature = stringResource(
                                        R.string.format_temperature_celsius,
                                        dataPoint.temperature
                                    ),
                                    weatherSymbol = dataPoint.weatherSymbol
                                )
                            }

                        }
                        when (val result = uiState.textForecast) {
                            is QueryState.Loading -> {
                                Text("Loading")
                            }

                            is QueryState.Error -> {
                                Text(
                                    text = stringResource(
                                        R.string.error_with_message,
                                        result.exception.message ?: ""
                                    ),
                                    modifier = Modifier.padding(MaterialTheme.spacing.cardPadding),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            is QueryState.Success -> {
                                result.data.forEach {
                                    Text(
                                        it.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        it.text
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun HourCell(
        hour: String,
        temperature: String,
        weatherSymbol: WeatherSymbolCode?,
        modifier: Modifier = Modifier
    ) {
        Column(
            modifier = modifier.width(56.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = hour,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (weatherSymbol != null) {
                WeatherSymbol(modifier = Modifier.size(24.dp), symbol = weatherSymbol)
            }

            Text(
                text = temperature,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }

    override fun detail(location: LatLng, referenceTime: Instant): DetailConfig {
        return DetailConfig.None
    }
}