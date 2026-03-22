package no.uio.ifi.in2000.team4.data.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

val PermissiveJson = Json {
    prettyPrint = true
    isLenient = true
    ignoreUnknownKeys = true
}

object KtorClient {
    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(PermissiveJson)
        }
    }
}