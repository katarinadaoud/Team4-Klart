package no.uio.ifi.in2000.team4.data.weather.repository

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.datasource.FakeWeatherDatasource
import no.uio.ifi.in2000.team4.data.weather.model.SunMovement
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import org.junit.Before
import org.junit.Test
import java.time.Instant
import kotlin.test.DefaultAsserter.assertNotNull

class ForecastRepositoryTest {
    private lateinit var fakeDatasource: FakeWeatherDatasource
    private lateinit var repository: ForecastRepository

    @Before
    fun setup() {
        fakeDatasource = FakeWeatherDatasource()

        val dummyTextRepo = object : TextForecastRepository {
            override suspend fun getForecastForNext24Hours(
                location: Coordinates,
                referenceTime: Instant
            ): List<TextForecast> = emptyList()
        }

        val dummySunriseRepo = object : SunriseRepository {
            override suspend fun getSunMovement(coordinates: Coordinates): SunMovement {
                throw NotImplementedError("Not implemented for this test")
            }

            override suspend fun getSunEventsFor24Hours(
                coordinates: Coordinates,
                referenceTime: Instant
            ): List<SunEvent> = emptyList()
        }

        repository = ForecastRepository(
            weatherDatasource = fakeDatasource,
            textForecastRepository = dummyTextRepo,
            sunriseRepository = dummySunriseRepo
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