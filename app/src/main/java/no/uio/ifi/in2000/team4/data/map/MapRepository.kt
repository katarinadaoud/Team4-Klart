package no.uio.ifi.in2000.team4.data.map

import javax.inject.Inject

class MapRepository @Inject constructor(
    private val mapShaderDatasource: MapShaderDatasource,
) {
    suspend fun fetchMapTexture(layerId: String): WeatherAnimation {
        return mapShaderDatasource.fetch(layerId)
    }
}