package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.datasource.ForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.NowcastDataSource
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.model.WindDirection
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DailyForecastSummary(
    val date: LocalDate,
    val minTemp: Double,
    val maxTemp: Double,
    val symbol: WeatherSymbolCode?,
    val windSpeed: Double?,
    val windDirection: WindDirection?
)

class LongTermForecastViewModel : ViewModel() {
    private val repository = WeatherRepository(
        nowcastDataSource = NowcastDataSource(), // Tmp. solution until weather classes are refactored
        forecastDataSource = ForecastDataSource()
    )
    private val _location = MutableStateFlow(Coordinates(0.0, 0.0))

    val forecastQuery = Query(
        function = { repository.getLocationForecast(_location.value) },
        scope = viewModelScope
    )

    val dailyForecast: StateFlow<QueryState<List<DailyForecastSummary>>> =
        forecastQuery.state.map { state ->
            when (state) {
                is QueryState.Success -> {
                    val localZone = ZoneId.systemDefault()
                    val today = LocalDate.now(localZone)

                    val grouped = state.data.groupBy {
                        Instant.parse(it.time).atZone(localZone).toLocalDate()
                    }

                    val summaries = grouped
                        .filterKeys { date -> date.isAfter(today) }
                        .map { (date, points) ->

                            val targetPoint = points.find {
                                Instant.parse(it.time).atZone(localZone).hour == 8
                            } ?: points.firstOrNull()

                            DailyForecastSummary(
                                date = date,
                                minTemp = points.minOf { it.temperature },
                                maxTemp = points.maxOf { it.temperature },
                                symbol = targetPoint?.weatherSymbol12h,
                                windSpeed = targetPoint?.windSpeed,
                                windDirection = targetPoint?.windDirection
                            )
                        }.take(7)

                    QueryState.Success(summaries)
                }

                else -> state as QueryState<Nothing>
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QueryState.Loading)

    fun updateLocation(location: Coordinates) {
        if (_location.value != location) {
            _location.value = location
            forecastQuery.refetch()
        }
    }
}