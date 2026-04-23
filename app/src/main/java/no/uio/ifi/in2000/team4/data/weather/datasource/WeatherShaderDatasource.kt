package no.uio.ifi.in2000.team4.data.weather.datasource

import android.util.Log
import io.ktor.client.call.body
import io.ktor.client.request.get
import no.uio.ifi.in2000.team4.data.network.KtorClient

private const val TAG = "WeatherShaderDS"

/**
 * Fetches the [WeatherAnimationSource] metadata from the API, then hands
 * it to [WeatherTextureDatasource] to download and decode all PNG frames.
 */
object WeatherShaderDatasource {

    // TODO: replace with real API base URL once the endpoint is live
    private const val BASE_URL = "https://api.klrt.no/v1/bakery/layer"

    /** Fetch animation metadata from the API, then decode all frames. */
    suspend fun fetch(layerId: String): WeatherAnimation {
        Log.i(TAG, "Fetching animation metadata for layer=$layerId")
        val source: WeatherAnimationSource =
            KtorClient.client.get("$BASE_URL/$layerId").body()
        Log.i(TAG, "Got ${source.frames.size} frames for ${source.layer}")
        return WeatherTextureDatasource.fetch(source)
    }
}
