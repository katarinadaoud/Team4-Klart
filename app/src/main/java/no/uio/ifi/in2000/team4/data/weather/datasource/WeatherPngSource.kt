package no.uio.ifi.in2000.team4.data.weather.datasource

/**
 * A simple (lng, lat) pair in WGS84 degrees.  Degrees east are positive
 * longitude; degrees north are positive latitude.
 */
data class LngLat(val lng: Double, val lat: Double)

/**
 * Metadata for a static weather PNG.
 *
 * Only 2 diagonal WGS84 corners are stored, not 4.  The reason is that the
 * upstream generator in `weather-shader/src/wms.ts` requests the PNG from
 * the WMS server using `crs=EPSG:3857`, so each image is an axis-aligned
 * Web Mercator rectangle and its footprint on Earth is fully described by
 * the two opposite corners.  The 4 render corners [WeatherTextureDatasource]
 * feeds to the shader are derived from these 2 diagonals by swapping
 * coordinates — no Mercator round-trip is needed.
 *
 * When we start hosting PNGs on Cloudflare this class is where the per-PNG
 * metadata will live: one constant per image, each pointing at its URL and
 * carrying the same 2 diagonals the generator used to render it.
 */
data class WeatherPngSource(
    val id: String,
    val url: String,
    val southWest: LngLat,
    val northEast: LngLat,
) {
    companion object {
        /** Southern Norway precipitation test PNG hosted on klrt.no. */
        val RAIN_KLRT = WeatherPngSource(
            id = "rain_klrt",
            url = "https://static.klrt.no/rain/image1.png",
            southWest = LngLat(lng = 4.42, lat = 57.67),
            northEast = LngLat(lng = 12.92, lat = 62.05),
        )
    }
}
