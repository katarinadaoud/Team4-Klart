package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastResponseDto
import no.uio.ifi.in2000.team4.ui.utils.location.limitedPrecision
import org.maplibre.android.geometry.LatLng
import javax.inject.Inject
import kotlin.math.roundToInt

class ForecastDataSource @Inject constructor(

){

    suspend fun getLocationForecastData(coordinates: LatLng): ForecastResponseDto {
        val reducedPrecision = coordinates.limitedPrecision(4)

        return client.get("https://api.met.no/weatherapi/locationforecast/2.0/compact") {
            parameter("lat", reducedPrecision.latitude)
            parameter("lon", reducedPrecision.longitude)

            if (coordinates.altitude != 0.0) {
                parameter("altitude", coordinates.altitude.roundToInt())
            }
        }.body()
    }
}
