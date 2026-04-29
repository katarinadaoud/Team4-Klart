package no.uio.ifi.in2000.team4.data.weather.repository

import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.datasource.SunTimes
import no.uio.ifi.in2000.team4.data.weather.datasource.SunriseDatasource
import java.time.LocalDate

class SunriseRepository(
    private val sunriseDatasource: SunriseDatasource = SunriseDatasource(),
) {

    suspend fun getSunTimes(
        coordinates: Coordinates,
        date: LocalDate = LocalDate.now()
    ): SunTimes? {
        return sunriseDatasource.getSunTimes(coordinates, date)
    }
}
