package no.uio.ifi.in2000.team4.data.weather.datasource

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import io.ktor.client.request.get
import io.ktor.client.statement.readRawBytes
import no.uio.ifi.in2000.team4.data.network.KtorClient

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

object WeatherTextureDatasource {

    /**
     * Fetch and decode all frames described by [source].
     *
     * The 4 render corners are derived once from the shared diagonal — SE
     * and NW are axis-swaps of SW and NE (see [WeatherAnimationSource] for
     * why this works).
     */
    suspend fun fetch(source: WeatherAnimationSource): WeatherAnimation {
        val sw = source.southWest
        val se = LngLat(lng = source.northEast.lng, lat = source.southWest.lat)
        val ne = source.northEast
        val nw = LngLat(lng = source.southWest.lng, lat = source.northEast.lat)

        Log.i(TAG, "source=${source.id} corners SW=$sw SE=$se NE=$ne NW=$nw")
        Log.i(TAG, "Fetching ${source.frames.size} frames for ${source.id}")

        val decoded = source.frames.map { frame ->
            Log.i(TAG, "Fetching frame time=${frame.time} url=${frame.url}")
            val pngBytes = KtorClient.client.get(frame.url).readRawBytes()
            val bitmap = BitmapFactory.decodeByteArray(pngBytes, 0, pngBytes.size)
                ?: error("Failed to decode PNG for frame time=${frame.time}")

            val width = bitmap.width
            val height = bitmap.height
            val pixels = decodeGreyscale(bitmap)
            bitmap.recycle()

            Log.i(TAG, "Decoded ${width}x${height} for frame time=${frame.time}")
            DecodedFrame(time = frame.time, width = width, height = height, pixels = pixels)
        }

        return WeatherAnimation(
            sourceId = source.id,
            sw = sw, se = se, ne = ne, nw = nw,
            frames = decoded,
        )
    }

    private fun decodeGreyscale(bitmap: Bitmap): ByteArray {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = ByteArray(w * h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val argb = bitmap.getPixel(x, y)
                pixels[y * w + x] = (argb and 0xFF).toByte()
            }
        }
        return pixels
    }
}
