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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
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
import no.uio.ifi.in2000.team4.data.weather.model.SunMovement
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.repository.DayTextForecastRepository
import no.uio.ifi.in2000.team4.data.weather.repository.SunpositionRepository
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.components.WeatherSymbol
import no.uio.ifi.in2000.team4.ui.theme.spacing
import org.maplibre.android.geometry.LatLng
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId


data class DayForecastUiState(
    val referenceTime: Instant = Instant.now(),
    val location: LatLng = LatLng(0.0, 0.0),
    val forecast: QueryState<List<WeatherDataPoint>> = QueryState.Loading,
    val textForecast: QueryState<List<TextForecast>> = QueryState.Loading,
    val sunMovement: QueryState<SunMovement> = QueryState.Loading
)

class DayForecastWidgetViewModel : ViewModel() {
    private val weatherRepository = WeatherRepository()
    private val sunpositionRepository = SunpositionRepository()
    private val dayTextRepo = DayTextForecastRepository()

    private val _uiState = MutableStateFlow(DayForecastUiState())
    val uiState = _uiState.asStateFlow()

    val forecast =
        Query({ weatherRepository.getLocationForecast(_uiState.value.location) }, viewModelScope)

    val textForecast = Query(
        function = {
            dayTextRepo.getForecastForNext24Hours(
                location = _uiState.value.location,
                referenceTime = _uiState.value.referenceTime
            )
        },
        scope = viewModelScope
    )

    // <-- ADD SUN MOVEMENT QUERY
    val sunMovement =
        Query({ sunpositionRepository.getSunMovement(_uiState.value.location) }, viewModelScope)

    init {
        viewModelScope.launch { forecast.state.collect { q -> _uiState.update { it.copy(forecast = q) } } }
        viewModelScope.launch {
            textForecast.state.collect { q ->
                _uiState.update {
                    it.copy(
                        textForecast = q
                    )
                }
            }
        }
        // <-- COLLECT SUN MOVEMENT STATE
        viewModelScope.launch {
            sunMovement.state.collect { q ->
                _uiState.update {
                    it.copy(
                        sunMovement = q
                    )
                }
            }
        }
    }

    fun updateLocation(location: LatLng) {
        _uiState.update { it.copy(location = location) }
        forecast.refetch()
        textForecast.refetch()
        sunMovement.refetch() // Don't forget to refetch sun movement!
    }

    fun updateReferenceTime(time: Instant) {
        _uiState.update { it.copy(referenceTime = time) }
        forecast.refetch()
        textForecast.refetch()
        sunMovement.refetch() // Don't forget to refetch sun movement!
    }
}

sealed interface TimelineItem {
    val time: Instant

    data class Weather(
        override val time: Instant,
        val data: WeatherDataPoint,
        val isNow: Boolean = false
    ) : TimelineItem

    data class Sunrise(override val time: Instant) : TimelineItem
    data class Sunset(override val time: Instant) : TimelineItem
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
                    val endOfWindow = uiState.referenceTime.plus(Duration.ofHours(24))

                    val timelineItems: MutableList<TimelineItem> =
                        result.data.mapNotNull { dataPoint ->
                            val instant = Instant.parse(dataPoint.time)
                            if (instant.isBefore(endOfWindow)) {
                                TimelineItem.Weather(
                                    time = instant,
                                    data = dataPoint,
                                    isNow = dataPoint == result.data.first()
                                )
                            } else null
                        }.toMutableList()

                    // 2. Inject Sunrise/Sunset Data safely
                    val currentSunMovement = uiState.sunMovement

                    if (currentSunMovement is QueryState.Success) {
                        val sunData = currentSunMovement.data

                        // Loop through all fetched sunrises (today and tomorrow)
                        sunData.sunriseTimes.forEach { timeStr ->
                            // Use OffsetDateTime to safely parse MET strings that lack seconds
                            val instant = OffsetDateTime.parse(timeStr).toInstant()

                            if (instant.isAfter(uiState.referenceTime) && instant.isBefore(
                                    endOfWindow
                                )
                            ) {
                                timelineItems.add(TimelineItem.Sunrise(instant))
                            }
                        }

                        // Loop through all fetched sunsets
                        sunData.sunsetTimes.forEach { timeStr ->
                            val instant = OffsetDateTime.parse(timeStr).toInstant()

                            if (instant.isAfter(uiState.referenceTime) && instant.isBefore(
                                    endOfWindow
                                )
                            ) {
                                timelineItems.add(TimelineItem.Sunset(instant))
                            }
                        }
                    }

                    // 3. Sort chronologically (This is what perfectly puts 21:30 between 21:00 and 22:00!)
                    timelineItems.sortBy { it.time }

                    Column {
                        LazyRow(
                            contentPadding = PaddingValues(MaterialTheme.spacing.cardPadding),
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.cardGap)
                        ) {
                            itemsIndexed(timelineItems) { _, item ->
                                val localTime = item.time.atZone(ZoneId.systemDefault())

                                when (item) {
                                    is TimelineItem.Weather -> {
                                        val hourStr =
                                            if (item.isNow) stringResource(R.string.now) else localTime.hour.toString()
                                        HourCell(
                                            hour = hourStr,
                                            temperature = stringResource(
                                                R.string.format_temperature_celsius,
                                                item.data.temperature
                                            ),
                                            weatherSymbol = item.data.weatherSymbol
                                        )
                                    }

                                    is TimelineItem.Sunrise -> {
                                        SunEventCell(
                                            timeStr = "%02d:%02d".format(
                                                localTime.hour,
                                                localTime.minute
                                            ),
                                            label = stringResource(R.string.astronomy_sunrise),
                                            icon = Icons.Filled.WbSunny
                                        )
                                    }

                                    is TimelineItem.Sunset -> {
                                        SunEventCell(
                                            timeStr = "%02d:%02d".format(
                                                localTime.hour,
                                                localTime.minute
                                            ),
                                            label = stringResource(R.string.astronomy_sunset),
                                            icon = Icons.Filled.WbTwilight
                                        )
                                    }
                                }
                            }
                        }
                        when (val textResult = uiState.textForecast) {
                            is QueryState.Loading -> {
                                Text(
                                    "Loading",
                                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.cardPadding)
                                )
                            }

                            is QueryState.Error -> {
                                Text(
                                    text = stringResource(
                                        R.string.error_with_message,
                                        textResult.exception.message ?: ""
                                    ),
                                    modifier = Modifier.padding(MaterialTheme.spacing.cardPadding),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            is QueryState.Success -> {
                                Column(modifier = Modifier.padding(horizontal = MaterialTheme.spacing.cardPadding)) {
                                    textResult.data.forEach {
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

@Composable
private fun SunEventCell(
    timeStr: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.width(56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = timeStr,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}