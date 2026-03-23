package no.uio.ifi.in2000.team4.weather.data.datasource
import io.ktor.client.call.body
import io.ktor.client.request.get
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import no.uio.ifi.in2000.team4.weather.data.dto.ForecastResponseDto

class ForecastDataSource {
    suspend fun getLocationForecastData(): ForecastResponseDto {
        val url =
            "https://in2000.api.met.no/weatherapi/locationforecast/2.0/compact?lat=59.9333&lon=10.7166"

        return client.get(url).body<ForecastResponseDto>()
    }
}