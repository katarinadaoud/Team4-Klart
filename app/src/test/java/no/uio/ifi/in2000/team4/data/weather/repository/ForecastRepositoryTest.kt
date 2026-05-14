package no.uio.ifi.in2000.team4.data.weather.repository

import androidx.collection.objectIntMap
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.location.LocationRepository
import no.uio.ifi.in2000.team4.data.weather.datasource.FakeWeatherDatasource
import no.uio.ifi.in2000.team4.data.weather.model.SunMovement
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import org.junit.Before
import org.junit.Test
import java.time.Instant
import kotlin.test.DefaultAsserter.assertNotNull

class ForecastRepositoryTest {
    private lateinit var fakeDatasource: FakeWeatherDatasource
    private lateinit var mockTextRepo: TextForecastRepository
    private lateinit var mockSunriseRepo: SunriseRepository
    private lateinit var mockLocationRepo: LocationRepository
    private lateinit var repository: ForecastRepository

    @Before
    fun setup() {
        fakeDatasource = FakeWeatherDatasource()

        mockTextRepo = mockk()
        mockSunriseRepo = mockk()
        mockLocationRepo = mockk()

        repository = ForecastRepository(
            weatherDatasource = fakeDatasource,
            textForecastRepository = mockTextRepo,
            sunriseRepository = mockSunriseRepo, // TODO: Include Sunrise test in this file, and replace Sunrise repo
            locationRepository = mockLocationRepo
        )
    }

    @Test
    fun getLatestWeatherData_mapJsonToForecastFlow() = runTest {
        repository.getLatestWeatherData()

        val result = repository.forecastFlow.first()

        result?.timeStep?.forEach { timeStep ->
            println(timeStep.time)
            println("Instant: Air Temperature: ${timeStep.instant.airTemperature.amount}")
            println("Next_1_Hour symbol code: ${timeStep.next1Hour?.symbolCode}")
            println("Next_6_Hour symbol code: ${timeStep.next6Hour?.symbolCode}")
            println("Next_12_Hour symbol code: ${timeStep.next12Hour?.symbolCode}")
            println()
        }

        assertNotNull("Forecast should not be null", result)
    }
}