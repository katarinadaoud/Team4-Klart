package no.uio.ifi.in2000.team4.ui.screens.forecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
import no.uio.ifi.in2000.team4.ui.utils.location.OSLO
import javax.inject.Inject

data class LocationState(
    val locationName: String? = null,
    val location: Coordinates = OSLO,
)

@HiltViewModel
class ForecastScreenViewModel @Inject constructor(
    private val repository: WeatherRepository

) : ViewModel() {

    private val _locationState = MutableStateFlow(LocationState())
    val locationState: StateFlow<LocationState> = _locationState.asStateFlow()

    val currentWeather =
        Query({ repository.getCurrentWeather(locationState.value.location) }, viewModelScope)
    val forecast =
        Query(
            { repository.getLocationForecast(locationState.value.location).take(48) },
            viewModelScope
        )

    fun updateLocation(name: String, coordinates: Coordinates) {
        _locationState.update {
            it.copy(
                location = coordinates,
                locationName = name
            )
        }

        currentWeather.refetch()
        forecast.refetch()
    }
}
