package no.uio.ifi.in2000.team4.data.map

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.readRawBytes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val TAG = "WeatherTextureDS"

/**
 * A single decoded frame: greyscale pixels ready for GPU upload.
 */
data class DecodedFrame(
    val time: String,
    val width: Int,
    val height: Int,
    val pixels: ByteArray,
)

/**
 * All decoded frames for one animation, plus the shared geographic bounds.
 * The shader layer uses [sw]/[se]/[ne]/[nw] to position the quad and cycles
 * through [frames] to animate.
 */
data class WeatherAnimation(
    val sourceId: String,
    val sw: LngLat,
    val se: LngLat,
    val ne: LngLat,
    val nw: LngLat,
    val frames: List<DecodedFrame>,
)

class MapTextureDatasource @Inject constructor(
    private val client: HttpClient
) {

    /**
     * Fetch and decode all frames described by [source].
     *
     * The 4 render corners are derived once from the shared diagonal — SE
     * and NW are axis-swaps of SW and NE (see [WeatherAnimationSource] for
     * why this works).
     *
     */
    suspend fun fetch(source: WeatherAnimationSource): WeatherAnimation {
        val sw = source.bounds.southWest
        val se = LngLat(lng = source.bounds.northEast.lng, lat = source.bounds.southWest.lat)
        val ne = source.bounds.northEast
        val nw = LngLat(lng = source.bounds.southWest.lng, lat = source.bounds.northEast.lat)

        Log.i(TAG, "source=${source.layer} corners SW=$sw SE=$se NE=$ne NW=$nw")
        Log.i(TAG, "Fetching ${source.frames.size} frames for ${source.layer}")

        // Download all frames in parallel, then decode off the main thread.
        // BitmapFactory.decodeByteArray and pixel extraction are CPU-bound —
        // running them on Dispatchers.Main caused ANR with 10+ frames.
        val decoded = coroutineScope {
            source.frames.map { frame ->
                async(Dispatchers.IO) {
                    Log.i(TAG, "Fetching frame time=${frame.time} url=${frame.url}")
                    val pngBytes = client.get(frame.url).readRawBytes()

                    withContext(Dispatchers.Default) {
                        val bitmap = BitmapFactory.decodeByteArray(pngBytes, 0, pngBytes.size)
                            ?: error("Failed to decode PNG for frame time=${frame.time}")

                        val width = bitmap.width
                        val height = bitmap.height
                        val pixels = decodeGreyscale(bitmap)
                        bitmap.recycle()

                        Log.i(TAG, "Decoded ${width}x${height} for frame time=${frame.time}")
                        DecodedFrame(
                            time = frame.time,
                            width = width,
                            height = height,
                            pixels = pixels
                        )
                    }
                }
            }.awaitAll()
        }

        return WeatherAnimation(
            sourceId = source.layer,
            sw = sw, se = se, ne = ne, nw = nw,
            frames = decoded,
        )
    }

    private fun decodeGreyscale(bitmap: Bitmap): ByteArray {
        val w = bitmap.width
        val h = bitmap.height
        val argbPixels = IntArray(w * h)
        bitmap.getPixels(argbPixels, 0, w, 0, 0, w, h)

        val grey = ByteArray(w * h)
        for (i in argbPixels.indices) {
            grey[i] = (argbPixels[i] and 0xFF).toByte()
        }
        return grey
    }

}
