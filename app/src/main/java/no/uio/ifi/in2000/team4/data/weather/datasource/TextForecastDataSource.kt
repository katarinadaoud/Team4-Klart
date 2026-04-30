package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.call.body
import io.ktor.client.request.get
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import no.uio.ifi.in2000.team4.data.weather.dto.TextForecastResponseDto

class TextForecastDataSource {
    suspend fun getTextForecast(): TextForecastResponseDto {
        return client.get("https://in2000.api.met.no/weatherapi/textforecast/3.0/landoverview")
            .body() // Safely deserializes into our TextForecastResponseDto
    }
}