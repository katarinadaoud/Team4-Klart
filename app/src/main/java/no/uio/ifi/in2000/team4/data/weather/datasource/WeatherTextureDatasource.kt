package no.uio.ifi.in2000.team4.data.weather.datasource

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import io.ktor.client.request.get
import io.ktor.client.statement.readRawBytes
import no.uio.ifi.in2000.team4.data.network.KtorClient
import no.uio.ifi.in2000.team4.ui.screens.map.WmsLayer
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.exp

/**
 * Decoded weather texture ready for GPU upload.
 *
 * @param width  pixel width of the texture
 * @param height pixel height of the texture
 * @param pixels greyscale bytes (one byte per pixel, row-major)
 * @param topLeftLng     longitude of the top-left corner
 * @param topLeftLat     latitude  of the top-left corner
 * @param bottomRightLng longitude of the bottom-right corner
 * @param bottomRightLat latitude  of the bottom-right corner
 */
data class WeatherTexture(
    val width: Int,
    val height: Int,
    val pixels: ByteArray,
    val topLeftLng: Double,
    val topLeftLat: Double,
    val bottomRightLng: Double,
    val bottomRightLat: Double,
)

object WeatherTextureDatasource {

    // EPSG:3857 bbox covering southern Norway (approx 58°N–72°N, 3°E–32°E)
    private const val BBOX = "333585,7395790,3565630,11220420"
    private const val IMG_SIZE = 512

    private const val BASE_URL =
        "https://public-victoria.met.no/wms?service=WMS&version=1.3.0&request=GetMap"

    /**
     * Fetch a single WMS PNG covering Norway, decode it to greyscale pixels,
     * and return the result with geographic bounds in lat/lng.
     */
    suspend fun fetch(layer: WmsLayer, time: String? = null): WeatherTexture {
        val timeParam = if (time != null) "&time=$time" else ""
        val url = "$BASE_URL" +
                "&layers=${layer.layerName}" +
                "&styles=" +
                timeParam +
                "&crs=EPSG:3857" +
                "&width=$IMG_SIZE&height=$IMG_SIZE" +
                "&format=image/png&transparent=true" +
                "&bbox=$BBOX"

        val pngBytes = KtorClient.client.get(url).readRawBytes()
        val bitmap = BitmapFactory.decodeByteArray(pngBytes, 0, pngBytes.size)
            ?: throw IllegalStateException("Failed to decode WMS PNG")

        val pixels = decodeGreyscale(bitmap)
        val w = bitmap.width
        val h = bitmap.height
        bitmap.recycle()

        // Convert EPSG:3857 bbox corners to lat/lng
        // bbox = minX, minY, maxX, maxY
        val (topLeftLat, topLeftLng) = epsg3857ToLatLng(333585.0, 11220420.0)
        val (bottomRightLat, bottomRightLng) = epsg3857ToLatLng(3565630.0, 7395790.0)

        return WeatherTexture(
            width = w,
            height = h,
            pixels = pixels,
            topLeftLng = topLeftLng,
            topLeftLat = topLeftLat,
            bottomRightLng = bottomRightLng,
            bottomRightLat = bottomRightLat,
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

    private fun epsg3857ToLatLng(x: Double, y: Double): Pair<Double, Double> {
        val lng = x / 20037508.34 * 180.0
        val latRad = y / 20037508.34 * PI
        val lat = Math.toDegrees(2.0 * atan(exp(latRad)) - PI / 2.0)
        return Pair(lat, lng)
    }
}
