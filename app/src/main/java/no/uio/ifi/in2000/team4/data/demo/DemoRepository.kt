package no.uio.ifi.in2000.team4.data.demo

import no.uio.ifi.in2000.team4.data.demo.models.CurrentWeather

class DemoRepository {
    private val demoDatasource = DemoDatasource()

    suspend fun getCurrentWeather(): CurrentWeather {
        val currentWeather = demoDatasource.getCurrentWeather()

        return CurrentWeather(
            location = currentWeather.locationName,
            temperature = currentWeather.temperatureInC
        )
    }
}