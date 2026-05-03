package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.call.body
import io.ktor.client.request.get
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import no.uio.ifi.in2000.team4.data.network.PermissiveJson
import no.uio.ifi.in2000.team4.data.weather.dto.TextForecastResponseDto
import java.io.File

interface TextForecastDataSource {
    suspend fun getTextForecast(): TextForecastResponseDto
}

class TextForecastDataSourceImpl() : TextForecastDataSource {
    override suspend fun getTextForecast(): TextForecastResponseDto {
        return client.get("https://in2000.api.met.no/weatherapi/textforecast/3.0/landoverview")
            .body() // Safely deserializes into our TextForecastResponseDto
    }
}
class TextForecastDataSourceMock() : TextForecastDataSource {
    override suspend fun getTextForecast(): TextForecastResponseDto {

        val file = File("src/test/java/resources/TextForecastTestData030526.geojson")

        if (!file.exists()) {
            throw IllegalStateException("Couldn't find file: ${file.absolutePath}")
        }
//        val url = this::class.java.getResource("/TextForecastTestData030526.geojson")
//            ?: throw IllegalStateException("Couldn't find file in resources folder")

        val jsonString = file.readText()

        return PermissiveJson.decodeFromString<TextForecastResponseDto>(jsonString)
    }
}