package no.uio.ifi.in2000.team4.data.uv

import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.uv.dtos.UvAlbedo
import no.uio.ifi.in2000.team4.data.uv.dtos.UvOctal
import no.uio.ifi.in2000.team4.data.uv.models.UvLevel
import no.uio.ifi.in2000.team4.data.uv.models.UvMeasurement
import javax.inject.Inject

class UvRepository @Inject constructor(
    private val niluDatasource: NiluDatasource
) {
    suspend fun getUvForecast(
        coordinates: Coordinates,
        octal: UvOctal,
        albedo: UvAlbedo,
    ): UvMeasurement? {
        val response = niluDatasource.fetchUvForecast(coordinates)
        val forecast = response.forecasts.firstOrNull() ?: return null
        val match = forecast.today.firstOrNull { it.octal == octal && it.albedo == albedo }
            ?: forecast.today.maxByOrNull { it.index }
            ?: return null

        return UvMeasurement(
            uvi = match.index,
            level = UvLevel.fromIndex(match.index)
        )
    }
}
