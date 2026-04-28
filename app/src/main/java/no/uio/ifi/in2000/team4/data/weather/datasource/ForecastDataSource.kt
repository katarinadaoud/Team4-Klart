package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.reducePrecision
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastResponseDto
import javax.inject.Inject
import kotlin.math.roundToInt

class ForecastDataSource @Inject constructor(

) {

    suspend fun getLocationForecastData(coordinates: Coordinates): ForecastResponseDto {
        val reducedPrecision = coordinates.reducePrecision(4)

        return client.get("https://in2000.api.met.no/weatherapi/locationforecast/2.0/compact") {
            parameter("lat", reducedPrecision.latitude)
            parameter("lon", reducedPrecision.longitude)

            if (coordinates.altitude != 0.0) {
                parameter("altitude", coordinates.altitude.roundToInt())
            }
        }.body()
    }
}
