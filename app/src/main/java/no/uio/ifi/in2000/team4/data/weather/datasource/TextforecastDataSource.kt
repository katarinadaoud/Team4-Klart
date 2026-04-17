package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.call.body
import io.ktor.client.request.get
import no.uio.ifi.in2000.team4.data.geojson.SerializableFeatureCollection
import no.uio.ifi.in2000.team4.data.network.KtorClient.client

class TextforecastDataSource {
    suspend fun getTextForecast(): SerializableFeatureCollection {
        return client.get("https://api.klrt.no/v1/forecasts/text").body()
    }
}