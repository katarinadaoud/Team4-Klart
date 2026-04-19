package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import org.maplibre.android.geometry.LatLng
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DailyForecastSummary(
    val date: LocalDate,
    val minTemp: Double,
    val maxTemp: Double,
    val symbol: WeatherSymbolCode?
)

class LongTermForecastViewModel : ViewModel() {
    private val repository = WeatherRepository()
    private val _location = MutableStateFlow(LatLng(0.0, 0.0))

    val forecastQuery = Query(
        function = { repository.getLocationForecast(_location.value) },
        scope = viewModelScope
    )

    val dailyForecast: StateFlow<QueryState<List<DailyForecastSummary>>> =
        forecastQuery.state.map { state ->
            when (state) {
                is QueryState.Success -> {
                    val grouped = state.data.groupBy {
                        Instant.parse(it.time).atZone(ZoneId.systemDefault()).toLocalDate()
                    }

                    val summaries = grouped.map { (date, points) ->
                        DailyForecastSummary(
                            date = date,
                            minTemp = points.minOf { it.temperature },
                            maxTemp = points.maxOf { it.temperature },
                            // trenger nok et "offisielt 12-timers" for å få riktig symbol
                            symbol = points.find {
                                Instant.parse(it.time).atZone(ZoneId.systemDefault()).hour == 12
                            }?.weatherSymbol ?: points.firstOrNull()?.weatherSymbol
                        )
                    }.take(7)

                    QueryState.Success(summaries)
                }

                else -> state as QueryState<Nothing>
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QueryState.Loading)

    fun updateLocation(location: LatLng) {
        if (_location.value != location) {
            _location.value = location
            forecastQuery.refetch()
        }
    }
}