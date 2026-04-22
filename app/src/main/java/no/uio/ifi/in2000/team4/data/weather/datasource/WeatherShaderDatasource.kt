package no.uio.ifi.in2000.team4.data.weather.datasource

import android.util.Log
import io.ktor.client.call.body
import io.ktor.client.request.get
import no.uio.ifi.in2000.team4.data.network.KtorClient
import no.uio.ifi.in2000.team4.data.weather.datasource.WeatherShaderDatasource.fetchHardcoded

private const val TAG = "WeatherShaderDS"

/**
 * Fetches the [WeatherAnimationSource] metadata from the API, then hands
 * it to [WeatherTextureDatasource] to download and decode all PNG frames.
 *
 * The base URL points at the endpoint your teammate is building. Until it's
 * live, use [fetchHardcoded] which returns the klrt.no test data so the
 * rest of the pipeline keeps working.
 */
object WeatherShaderDatasource {

    // TODO: replace with real API base URL once the endpoint is live
    private const val BASE_URL = "https://api.example.com/weather-shader"

    /** Fetch animation metadata from the API, then decode all frames. */
    suspend fun fetch(layerId: String): WeatherAnimation {
        Log.i(TAG, "Fetching animation metadata for layer=$layerId")
        val source: WeatherAnimationSource =
            KtorClient.client.get("$BASE_URL/$layerId").body()
        Log.i(TAG, "Got ${source.frames.size} frames for ${source.id}")
        return WeatherTextureDatasource.fetch(source)
    }

    /**
     * Hardcoded fallback using the klrt.no test PNG while the real API is
     * being built.  Returns a single-frame "animation" so the rest of the
     * pipeline (ViewModel, shader, animation loop) exercises the same code
     * path.  Delete this once the API is live.
     */
    suspend fun fetchHardcoded(): WeatherAnimation {
        val source = WeatherAnimationSource(
            id = "rain_klrt",
            southWest = LngLat(lng = -19.004276, lat = 49.7842),
            northEast = LngLat(lng = 61.0355, lat = 76.051703),
            frames = listOf(
                WeatherFrame(
                    time = "2026-04-16T01:00Z",
                    url = "https://static.klrt.no/rain/image1.png"
                ),
                WeatherFrame(
                    time = "2026-04-16T02:00Z",
                    url = "https://static.klrt.no/rain/image2.png"
                ),
                WeatherFrame(
                    time = "2026-04-16T03:00Z",
                    url = "https://static.klrt.no/rain/image3.png"
                ),
                WeatherFrame(
                    time = "2026-04-16T04:00Z",
                    url = "https://static.klrt.no/rain/image4.png"
                ),
                WeatherFrame(
                    time = "2026-04-16T05:00Z",
                    url = "https://static.klrt.no/rain/image5.png"
                ),
                WeatherFrame(
                    time = "2026-04-16T06:00Z",
                    url = "https://static.klrt.no/rain/image6.png"
                ),
                WeatherFrame(
                    time = "2026-04-16T07:00Z",
                    url = "https://static.klrt.no/rain/image7.png"
                ),
                WeatherFrame(
                    time = "2026-04-16T08:00Z",
                    url = "https://static.klrt.no/rain/image8.png"
                ),
                WeatherFrame(
                    time = "2026-04-16T09:00Z",
                    url = "https://static.klrt.no/rain/image8.png"
                ),
                WeatherFrame(
                    time = "2026-04-16T10:00Z",
                    url = "https://static.klrt.no/rain/image10.png"
                ),
            )
        )
        return WeatherTextureDatasource.fetch(source)
    }
}
