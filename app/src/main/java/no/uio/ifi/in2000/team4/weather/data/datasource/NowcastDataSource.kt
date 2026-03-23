package no.uio.ifi.in2000.team4.weather.data.datasource

import io.ktor.client.call.body
import io.ktor.client.request.get
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import no.uio.ifi.in2000.team4.weather.data.dto.ForecastResponseDto

class NowcastDataSource {
    suspend fun getWeatherData(): ForecastResponseDto {
        val url =
            "https://in2000.api.met.no/weatherapi/nowcast/2.0/complete?lat=59.9333&lon=10.7166"

        return client.get(url).body<ForecastResponseDto>()
    }
}