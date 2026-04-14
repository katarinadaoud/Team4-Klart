package no.uio.ifi.in2000.team4.data.alerts

import io.ktor.client.HttpClient
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.decodeFromStream
import no.uio.ifi.in2000.team4.data.alerts.models.dtos.Alerts
import no.uio.ifi.in2000.team4.data.network.KtorClient
import no.uio.ifi.in2000.team4.data.network.PermissiveJson

class KlartDatasource(val client: HttpClient = KtorClient.client) {
    @OptIn(ExperimentalSerializationApi::class)
    suspend fun getAlerts(): Alerts {
        val response = client.get("https://api.klrt.no/v1/alerts/aggregated?offset=1")

        if (response.status == HttpStatusCode.InternalServerError) {
            throw ServerResponseException(response, response.status.description)
        }

        val alerts: Alerts = withContext(Dispatchers.Default) {
            val stream = response.bodyAsChannel().toInputStream()
            PermissiveJson.decodeFromStream(stream)
        }

        return alerts
    }
}