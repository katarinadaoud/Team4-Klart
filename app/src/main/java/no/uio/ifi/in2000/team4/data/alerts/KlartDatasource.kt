package no.uio.ifi.in2000.team4.data.alerts

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.ExperimentalSerializationApi
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.Alerts
import no.uio.ifi.in2000.team4.data.network.KtorClient

class KlartDatasource(val client: HttpClient = KtorClient.client) {
    @OptIn(ExperimentalSerializationApi::class)
    suspend fun getAlerts(): Alerts {
        val response = client.get("https://api.klrt.no/v1/alerts/aggregated")

        if (response.status == HttpStatusCode.InternalServerError) {
            throw ServerResponseException(response, response.status.description)
        }

        // Ideally we should also handle error responses
        return response.body()
    }
}