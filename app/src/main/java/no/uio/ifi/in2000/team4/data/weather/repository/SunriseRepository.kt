package no.uio.ifi.in2000.team4.data.weather.repository

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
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

    suspend fun getSunTimesRange(
        coordinates: Coordinates,
        dates: List<LocalDate>
    ): List<SunTimes> = coroutineScope {
        dates
            .map { date -> async { sunriseDatasource.getSunTimes(coordinates, date) } }
            .awaitAll()
            .filterNotNull()
    }
}
