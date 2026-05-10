package no.uio.ifi.in2000.team4.data.weather.datasource

import kotlinx.serialization.decodeFromString
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.dto.*
import java.time.LocalDate
import javax.inject.Inject
 import no.uio.ifi.in2000.team4.data.network.PermissiveJson

class FakeWeatherDatasource @Inject constructor() : WeatherDatasource {

    override suspend fun fetchForecast(coordinates: Coordinates): ForecastResponseDto {
        val url = this::class.java.getResource("/metapi/forecastCompleteOslo040526.json")
            ?: throw IllegalStateException("Could not find forecast file in resources")

        return PermissiveJson.decodeFromString(url.readText())
    }

    override suspend fun fetchNowcast(coordinates: Coordinates): NowcastResponseDto {
        val url = this::class.java.getResource("/metapi/nowcastOslo040526.json")
            ?: throw IllegalStateException("Could not find nowcast file in resources")

        return PermissiveJson.decodeFromString(url.readText())
    }

    override suspend fun fetchSunrise(coordinates: Coordinates, date: LocalDate): SunriseResponseDto {
        TODO("Not yet implemented")
    }

    override suspend fun fetchTextForecast(): TextForecastResponseDto {
        TODO("Not yet implemented")
    }
}