package no.uio.ifi.in2000.team4.data.network

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.cache.HttpCache
import io.ktor.client.plugins.compression.ContentEncoding
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.ANDROID
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import no.uio.ifi.in2000.team4.data.geojson.FeatureCollectionSerializer
import no.uio.ifi.in2000.team4.data.geojson.FeatureSerializer
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import javax.inject.Singleton

val PermissiveJson = Json {
    prettyPrint = true
    isLenient = true
    ignoreUnknownKeys = true
    coerceInputValues = true
    serializersModule = SerializersModule {
        contextual(Feature::class, FeatureSerializer)
        contextual(FeatureCollection::class, FeatureCollectionSerializer)
    }
}

object KtorClient {
    val clientWithEngine: (engine: HttpClientEngine) -> HttpClient = { engine -> // TODO: Refactor client
        HttpClient(engine) {
            install(UserAgent) {
                agent = "IN2000 Team4"
            }
            install(HttpCache)

            install(ContentNegotiation) {
                json(PermissiveJson)
            }
            install(Logging) {
                logger = Logger.ANDROID
                level = LogLevel.HEADERS
            }

            install(ContentEncoding) {
                gzip()
            }
        }
    }

    val client = clientWithEngine(OkHttp.create())
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient = KtorClient.client
}