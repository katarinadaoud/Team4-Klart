package no.uio.ifi.in2000.team4.data.weather.repository

import no.uio.ifi.in2000.team4.data.weather.datasource.SunriseDataSource
import no.uio.ifi.in2000.team4.data.weather.model.SunMovement
import org.maplibre.android.geometry.LatLng
import java.time.LocalDate

class SunpositionRepository(
    private val sunriseDataSource: SunriseDataSource = SunriseDataSource()
) {
    suspend fun getSunMovement(coordinates: LatLng): SunMovement {
        // Fetch Today
        val todayResponse = sunriseDataSource.getSunriseData(coordinates, LocalDate.now())
        val todayProps = todayResponse.properties

        // Fetch Tomorrow
        val tomorrowResponse =
            sunriseDataSource.getSunriseData(coordinates, LocalDate.now().plusDays(1))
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
}