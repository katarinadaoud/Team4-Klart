package no.uio.ifi.in2000.team4.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import no.uio.ifi.in2000.team4.data.query.Query
import no.uio.ifi.in2000.team4.data.weather.repository.WeatherRepository

class HomeScreenViewModel : ViewModel() {
    private val repository = WeatherRepository()

    val data = Query({ repository.getCurrentWeather() }, viewModelScope)
}