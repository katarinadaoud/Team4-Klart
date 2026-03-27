package no.uio.ifi.in2000.team4.data.alerts

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import no.uio.ifi.in2000.team4.data.network.KtorClient
import org.maplibre.geojson.Feature

class GeojsonDatasource {
    suspend fun featureFromUrl(url: String): Feature {
        val httpResponse = KtorClient.client.get(url)
        return Feature.fromJson(httpResponse.bodyAsText())
    }
}