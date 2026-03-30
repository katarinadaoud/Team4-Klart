package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastResponseDto
import no.uio.ifi.in2000.team4.data.weather.model.Coordinates
import no.uio.ifi.in2000.team4.data.weather.util.truncateTo4Decimals
class ForecastDataSource {

    suspend fun getLocationForecastData(coordinates: Coordinates): ForecastResponseDto {
        return client.get("https://api.met.no/weatherapi/locationforecast/2.0/compact") {
            parameter("lat", coordinates.lat.truncateTo4Decimals())
            parameter("lon", coordinates.lon.truncateTo4Decimals())
            coordinates.altitude?.let { parameter("altitude", it) }
        }.body()
    }
}
