package no.uio.ifi.in2000.team4.data.map

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import javax.inject.Inject

private const val TAG = "WeatherShaderDS"

/**
 * Fetches the [WeatherAnimationSource] metadata from the API, then hands
 * it to [MapTextureDatasource] to download and decode all PNG frames.
 */
class MapShaderDatasource @Inject constructor(
    private val client: HttpClient,
    private val mapTextureDatasource: MapTextureDatasource
) {
    private val baseUrl = "https://api.klrt.no/v1/bakery/layer"

    /** Fetch animation metadata from the API, then decode all frames. */
    suspend fun fetch(layerId: String): WeatherAnimation {
        Log.i(TAG, "Fetching animation metadata for layer=$layerId")
        val source: WeatherAnimationSource =
            client.get("$baseUrl/$layerId").body()
        Log.i(TAG, "Got ${source.frames.size} frames for ${source.layer}")
        return mapTextureDatasource.fetch(source)
    }
}
