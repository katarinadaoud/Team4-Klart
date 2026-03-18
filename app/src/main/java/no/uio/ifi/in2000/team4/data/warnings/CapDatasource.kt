package no.uio.ifi.in2000.team4.data.warnings

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import no.uio.ifi.in2000.team4.data.network.KtorClient
import no.uio.ifi.in2000.team4.data.network.PermissiveJson
import no.uio.ifi.in2000.team4.data.warnings.models.dtos.CapResponseDto

class CapDatasource {
    suspend fun fromJsonUrl(url: String): CapResponseDto {
        val httpResponse = KtorClient.client.get(url)
        return PermissiveJson.decodeFromString<CapResponseDto>(httpResponse.bodyAsText())
    }
}