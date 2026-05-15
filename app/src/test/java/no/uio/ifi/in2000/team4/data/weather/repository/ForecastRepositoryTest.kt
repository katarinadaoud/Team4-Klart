package no.uio.ifi.in2000.team4.data.weather.repository

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team4.data.location.LocationRepository
import no.uio.ifi.in2000.team4.data.query.QueryState
import no.uio.ifi.in2000.team4.data.weather.datasource.FakeWeatherDatasource
import no.uio.ifi.in2000.team4.data.weather.model.Forecast
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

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

        every { mockLocationRepo.locationFlow } returns flowOf(mockk(relaxed = true))

        repository = ForecastRepository(
            weatherDatasource = fakeDatasource,
            textForecastRepository = mockTextRepo,
            sunriseRepository = mockSunriseRepo, // TODO: Include Sunrise test in this file, and replace Sunrise repo
            locationRepository = mockLocationRepo
        )
    }

    private suspend fun fetchForecast(): Forecast {
        repository.getLatestWeatherData()

        val result = repository.forecastFlow.first { it !is QueryState.Loading }
        assertTrue(result is QueryState.Success, "Expected Success, result: $result")

        return result.data

    }

    @Test
    fun `forecast for next hour contains correct weather symbol`() = runTest {
        val forecast = fetchForecast()


        val actualSymbol = forecast.timeStep.first().next1Hour?.symbolCode
        val expectedSymbol = WeatherSymbolCode.PARTLYCLOUDY_DAY
        val illegalSymbol = WeatherSymbolCode.UNKNOWN

        assertEquals(expectedSymbol, actualSymbol, "Expected and actual symbol did not match")
        assertNotEquals(illegalSymbol, actualSymbol, "Illegal and actual symbol did match")
    }

    @Test
    fun `forecast for next hour contains correct air temperature`() = runTest {
        val forecast = fetchForecast()

        val actualAirTemperature = forecast.timeStep.first().instant.airTemperature.amount
        val expectedAirTemperature = 10.3

        assertEquals(expectedAirTemperature, actualAirTemperature, "Expected and actual air temperature did not match")
    }

    @Test
    fun `print weather symbol codes to terminal`() = runTest {
        val forecast = fetchForecast()

        // Printing for terminal debugging
        forecast.timeStep.forEach { timeStep ->
            println(timeStep.time)
            println("Instant: Air Temperature: ${timeStep.instant.airTemperature.amount}")
            println("Next_1_Hour symbol code: ${timeStep.next1Hour?.symbolCode}")
            println("Next_6_Hour symbol code: ${timeStep.next6Hour?.symbolCode}")
            println("Next_12_Hour symbol code: ${timeStep.next12Hour?.symbolCode}")
            println()
        }
    }
}