package no.uio.ifi.in2000.team4.ui.screens.forecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository
class ForecastScreenViewModel : ViewModel() {
    private val repository = WeatherRepository()

    val currentWeather = Query({ repository.getCurrentWeather() }, viewModelScope)
    val forecast = Query({ repository.getLocationForecast().take(48) }, viewModelScope)
}
