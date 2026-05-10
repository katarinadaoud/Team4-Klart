package no.uio.ifi.in2000.team4.data.weather.repository

import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherDatasource
import no.uio.ifi.in2000.team4.data.weather.model.SunMovement
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import javax.inject.Inject

sealed interface SunEvent {
    val time: Instant

    data class Sunrise(override val time: Instant) : SunEvent
    data class Sunset(override val time: Instant) : SunEvent
}

interface SunriseRepository {
    suspend fun getSunMovement(coordinates: Coordinates): SunMovement
    suspend fun getSunEventsFor24Hours(
        coordinates: Coordinates,
        referenceTime: Instant
    ): List<SunEvent>
}

class SunpositionRepository @Inject constructor(
//    private val sunriseDataSource: SunriseDataSource = SunriseDataSource()
    private val weatherDatasource: WeatherDatasource
): SunriseRepository {
    override suspend fun getSunMovement(coordinates: Coordinates): SunMovement {
        // Fetch Today
        val todayResponse = weatherDatasource.fetchSunrise(coordinates, LocalDate.now())
        val todayProps = todayResponse.properties

        // Fetch Tomorrow
        val tomorrowResponse =
            weatherDatasource.fetchSunrise(coordinates, LocalDate.now().plusDays(1))
        val tomorrowProps = tomorrowResponse.properties

        // Combine the times into lists
        val sunrises = listOfNotNull(todayProps.sunrise?.time, tomorrowProps.sunrise?.time)
        val sunsets = listOfNotNull(todayProps.sunset?.time, tomorrowProps.sunset?.time)

        return SunMovement(
            sunriseTimes = sunrises,
            sunsetTimes = sunsets,
            isMidnightSun = todayProps.solarmidnight?.visible == true,
            isPolarNight = todayProps.solarnoon?.visible == false
        )
    }

    override suspend fun getSunEventsFor24Hours(
        coordinates: Coordinates,
        referenceTime: Instant
    ): List<SunEvent> {
        val todayResponse = weatherDatasource.fetchSunrise(coordinates, LocalDate.now())
        val tomorrowResponse =
            weatherDatasource.fetchSunrise(coordinates, LocalDate.now().plusDays(1))

        val endOfWindow = referenceTime.plus(Duration.ofHours(24))
        val events = mutableListOf<SunEvent>()

        fun processEvent(timeStr: String?, isSunrise: Boolean) {
            if (timeStr == null) return
            try {
                val instant = OffsetDateTime.parse(timeStr).toInstant()
                if (instant.isAfter(referenceTime) && instant.isBefore(endOfWindow)) {
                    if (isSunrise) events.add(SunEvent.Sunrise(instant))
                    else events.add(SunEvent.Sunset(instant))
                }
            } catch (e: Exception) { /* Ignore malformed dates */
            }
        }

        listOf(todayResponse, tomorrowResponse).forEach { response ->
            processEvent(response.properties.sunrise?.time, isSunrise = true)
            processEvent(response.properties.sunset?.time, isSunrise = false)
        }

        return events
    }
}