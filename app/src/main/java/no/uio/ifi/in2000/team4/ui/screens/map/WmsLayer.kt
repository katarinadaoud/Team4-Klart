package no.uio.ifi.in2000.team4.ui.screens.map

/**
 * Available WMS weather layers from MET Norway Victoria service.
 *
 * Victoria uses WMS 1.3.0. If no time parameter is provided,
 * Victoria automatically serves the latest available image.
 * Nordic layers use MEPS model (2.5km resolution).
 *
 * @see <a href="https://public-victoria.met.no/docs">Victoria docs</a>
 */
enum class WmsLayer(
    val displayName: String,
    val layerName: String,
    val styleName: String = ""
) {
    PRECIPITATION(
        displayName = "Nedbør",
        layerName = "precipitation_amount_1h_meps_det_vdiv_2_5km_calculations"
    ),

    TEMPERATURE(
        displayName = "Temperatur",
        layerName = "air_temperature_2m_meps_det_vdiv_2_5km_calculations",
        styleName = "Blue-red_temperature_gradient"
    ),

    WIND(
        displayName = "Vind",
        layerName = "wind_10m_vector_meps_det_vdiv_2_5km_calculations",
        styleName = "wind_barb"
    );

    /**
     * Builds a WMS tile URL template.
     *
     * @param time optional ISO 8601 timestamp (e.g. "2026-03-24T12:00:00Z").
     *             When null, Victoria serves the latest available image.
     */
    fun buildUrlTemplate(time: String? = null): String {
        val timeParam = if (time != null) "&time=$time" else ""
        return "$BASE_URL" +
                "&layers=$layerName" +
                "&styles=$styleName" +
                timeParam +
                "&$TILE_PARAMS"
    }

    companion object {
        private const val BASE_URL =
            "https://public-victoria.met.no/wms?service=WMS&version=1.3.0&request=GetMap"
        private const val TILE_PARAMS =
            "format=image/png&transparent=true" +
                    "&crs=EPSG:3857&width=512&height=512&bbox={bbox-epsg-3857}"
    }
}
