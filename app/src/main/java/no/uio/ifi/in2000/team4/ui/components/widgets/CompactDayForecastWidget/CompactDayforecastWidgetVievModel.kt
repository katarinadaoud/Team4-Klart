// team4/ui/components/widgets/CompactDayForecastWidget/CompactDayforecastWidgetVievModel.kt
package no.uio.ifi.in2000.team4.ui.components.widgets.CompactDayForecastWidget

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.datasource.ForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.NowcastDataSource
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

data class CompactColumnUiModel(
    val timeLabel: String,
    val symbolCode: String,
    val temperature: Int
)

data class CompactDayForecastUiState(
    val columns: List<CompactColumnUiModel> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class CompactDayForecastViewModel(
//    private val weatherRepository: WeatherRepository = WeatherRepository(
//        nowcastDataSource = NowcastDataSource(), // Tmp. solution until weather classes are refactored
//        forecastDataSource = ForecastDataSource()
//    )
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompactDayForecastUiState())
    val uiState: StateFlow<CompactDayForecastUiState> = _uiState.asStateFlow()

    private val hourFormatter = DateTimeFormatter.ofPattern("HH")

//    fun loadForecast(location: Coordinates) {
//        viewModelScope.launch {
//            _uiState.value = CompactDayForecastUiState(isLoading = true)
//            try {
//                // Fetch the standard location forecast using the new method
//                val allForecasts = weatherRepository.getForecast(location)
//
//                val now = Instant.now().minusSeconds(3600)
//                val futurePoints = allForecasts.filter {
//                    Instant.parse(it.time).isAfter(now)
//                }
//
//                val selectedIndices = listOf(0, 6, 12, 18)
//
//                val columns = selectedIndices.mapNotNull { index ->
//                    futurePoints.getOrNull(index)?.let { point ->
//                        val startTime = Instant.parse(point.time).atZone(ZoneId.systemDefault())
//                        val endTime = startTime.plusHours(6)
//
//                        val startStr = startTime.format(hourFormatter)
//                        val endStr = endTime.format(hourFormatter)
//
//                        CompactColumnUiModel(
//                            timeLabel = "$startStr-$endStr",
//                            // Using the correct property names mapped from WeatherDataPoint
//                            symbolCode = point.weatherSymbol6h?.name
//                                ?: point.weatherSymbol?.name
//                                ?: "CLEARSKY_DAY",
//                            temperature = point.temperature.roundToInt()
//                        )
//                    }
//                }
//
//                _uiState.value = CompactDayForecastUiState(columns = columns, isLoading = false)
//
//            } catch (e: Exception) {
//                Log.e("CompactDayForecast", "Failed to fetch", e)
//                _uiState.value =
//                    CompactDayForecastUiState(error = "Kunne ikke laste varsel", isLoading = false)
//            }
//        }
//    }
}