package no.uio.ifi.in2000.team4.ui.screens.forecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import org.maplibre.android.geometry.LatLng

data class ForecastScreenSate(
    val locationName: String = "Oslo",
    val location: LatLng = OSLO,
)


class ForecastScreenViewModel : ViewModel() {
    private val repository = WeatherRepository()

    private val _state = MutableStateFlow(ForecastScreenSate())
    val state: StateFlow<ForecastScreenSate> = _state.asStateFlow()

    val currentWeather =
        Query({ repository.getCurrentWeather(state.value.location) }, viewModelScope)
    val forecast =
        Query({ repository.getLocationForecast(state.value.location).take(48) }, viewModelScope)

    fun updateLocation(name: String, coordinates: LatLng) {
        _state.update {
            it.copy(
                location = coordinates,
                locationName = name
            )
        }

        currentWeather.refetch()
        forecast.refetch()
    }
}
