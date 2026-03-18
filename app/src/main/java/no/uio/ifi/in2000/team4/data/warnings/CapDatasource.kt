package no.uio.ifi.in2000.team4.data.warnings

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import no.uio.ifi.in2000.team4.data.network.KtorClient
import no.uio.ifi.in2000.team4.data.network.PermissiveJson
import no.uio.ifi.in2000.team4.data.warnings.models.dtos.CapResponseDto

class CapDatasource {
    suspend fun fromJsonUrl(url: String): CapResponseDto {
        val httpResponse = KtorClient.client.get(url)

        // Meteoalarm stores their CAP files in object storage, which causes
        // ContentNegotiation to fail as the response type is not application/json.
        // The simplest workaround is to take the textual response and parse it.
        return PermissiveJson.decodeFromString<CapResponseDto>(httpResponse.bodyAsText())
    }
}