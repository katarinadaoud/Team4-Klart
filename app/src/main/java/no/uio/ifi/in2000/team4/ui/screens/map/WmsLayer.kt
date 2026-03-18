package no.uio.ifi.in2000.team4.ui.screens.map

import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Available WMS weather layers from MET Norway Victoria service.
 *
 * Victoria uses WMS 1.3.0 and requires a TIME parameter.
 * Nordic layers use MEPS model (2.5km resolution).
 *
 * @see <a href="https://public-victoria.met.no/docs">Victoria docs</a>
 */
enum class WmsLayer(
    val displayName: String,
    val layerName: String
) {
    PRECIPITATION(
        displayName = "Nedbør",
        layerName = "precipitation_amount_1h_meps_det_vdiv_2_5km_calculations"
    ),

    TEMPERATURE(
        displayName = "Temperatur",
        layerName = "air_temperature_2m_meps_det_vdiv_2_5km_calculations"
    ),

    WIND(
        displayName = "Vind",
        layerName = "wind_10m_vector_meps_det_vdiv_2_5km_calculations"
    );

    /**
     * Builds a WMS GetMap URL template with the next whole hour as TIME.
     * MapLibre replaces {bbox-epsg-3857} with the tile bounding box.
     */
    fun buildUrlTemplate(): String {
        val time = nextWholeHourUtc()
        return "$BASE_URL" +
                "&LAYERS=$layerName" +
                "&STYLES=" +
                "&TIME=$time" +
                "&$TILE_PARAMS"
    }

    companion object {
        private const val BASE_URL =
            "https://public-victoria.met.no/wms?SERVICE=WMS&VERSION=1.3.0&REQUEST=GetMap"
        private const val TILE_PARAMS =
            "FORMAT=image/png&TRANSPARENT=TRUE" +
                    "&CRS=EPSG:3857&WIDTH=256&HEIGHT=256&BBOX={bbox-epsg-3857}"

        private val TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssX")

        fun nextWholeHourUtc(): String {
            val now = ZonedDateTime.now(ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.HOURS)
                .plusHours(1)
            return TIME_FORMAT.format(now)
        }
    }
}
