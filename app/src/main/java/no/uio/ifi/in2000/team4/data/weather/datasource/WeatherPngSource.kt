package no.uio.ifi.in2000.team4.data.weather.datasource

/**
 * Describes a static weather PNG hosted at [url] together with the 2 diagonal
 * WGS84 corners that were used to render it.
 *
 * The PNG is assumed to have been rendered in EPSG:3857 (Web Mercator) against
 * the Mercator bbox formed by these 2 corners, matching the upstream JS
 * generator in `weather-shader/src/wms.ts`.  The 4 render corners are derived
 * from this at load time in [WeatherTextureDatasource.fetch].
 */
data class LngLat(val lng: Double, val lat: Double)

data class WeatherPngSource(
    val id: String,
    val url: String,
    val southWest: LngLat,
    val northEast: LngLat,
) {
    companion object {
        val RAIN_KLRT = WeatherPngSource(
            id = "rain_klrt",
            url = "https://static.klrt.no/rain/image1.png",
            southWest = LngLat(lng = 4.42, lat = 57.67),
            northEast = LngLat(lng = 12.92, lat = 62.05),
        )
    }
}
