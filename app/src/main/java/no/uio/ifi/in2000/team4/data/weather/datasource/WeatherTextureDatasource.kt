package no.uio.ifi.in2000.team4.data.weather.datasource

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import io.ktor.client.request.get
import io.ktor.client.statement.readRawBytes
import no.uio.ifi.in2000.team4.data.network.KtorClient

private const val TAG = "WeatherTextureDS"

/**
 * Decoded weather texture ready for GPU upload.
 *
 * The 4 geographic corners are given in (lng, lat) in standard order
 * SW → SE → NE → NW and together describe the PNG's footprint on Earth.
 * For every current PNG source the 4 corners form an axis-aligned lng/lat
 * rectangle (because the PNG is rendered in EPSG:3857), but the type keeps
 * all four explicit so the shader layer can handle non-axis-aligned quads
 * without another API change.
 */
data class WeatherTexture(
    val sourceId: String,
    val width: Int,
    val height: Int,
    val pixels: ByteArray,
    val sw: LngLat,
    val se: LngLat,
    val ne: LngLat,
    val nw: LngLat,
)

object WeatherTextureDatasource {

    /**
     * Fetch [source]'s PNG, decode it to greyscale pixels, and expand the
     * 2 diagonal corners stored on [WeatherPngSource] into the 4 render
     * corners the shader layer needs.
     *
     * The expansion is a pure axis-swap: since the PNG was rendered in
     * EPSG:3857 against an axis-aligned Mercator rectangle, its footprint
     * on Earth is an axis-aligned lng/lat rectangle where
     *   - SE shares SW's lat and NE's lng
     *   - NW shares NE's lat and SW's lng
     * No trigonometry, no Mercator round-trip — the corners are just the
     * 4 combinations of the 2 diagonal points' lng/lat values.
     */
    suspend fun fetch(source: WeatherPngSource): WeatherTexture {
        val sw = source.southWest
        val se = LngLat(lng = source.northEast.lng, lat = source.southWest.lat)
        val ne = source.northEast
        val nw = LngLat(lng = source.southWest.lng, lat = source.northEast.lat)

        Log.i(TAG, "source=${source.id} corners SW=$sw SE=$se NE=$ne NW=$nw")
        Log.i(TAG, "Fetching PNG id=${source.id} url=${source.url}")

        val pngBytes = KtorClient.client.get(source.url).readRawBytes()
        val bitmap = BitmapFactory.decodeByteArray(pngBytes, 0, pngBytes.size)
            ?: error("Failed to decode PNG for source=${source.id}")

        val width = bitmap.width
        val height = bitmap.height
        val pixels = decodeGreyscale(bitmap)
        bitmap.recycle()

        Log.i(TAG, "Decoded ${width}x${height} for ${source.id}")

        return WeatherTexture(
            sourceId = source.id,
            width = width,
            height = height,
            pixels = pixels,
            sw = sw,
            se = se,
            ne = ne,
            nw = nw,
        )
    }

    /**
     * Flatten an ARGB bitmap to a single greyscale byte per pixel using the
     * blue channel.  The upstream PNG is rendered as a greyscale image so
     * R == G == B and any channel works; blue is arbitrary.  Row-major,
     * matching the PNG's top-left-origin layout, which is also what the
     * fragment shader's `v_texCoord` assumes.
     */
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
