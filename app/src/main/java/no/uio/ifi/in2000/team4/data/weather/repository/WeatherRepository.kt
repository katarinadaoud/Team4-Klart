package no.uio.ifi.in2000.team4.data.weather.repository

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team4.data.network.PermissiveJson
import no.uio.ifi.in2000.team4.data.weather.datasource.ForecastDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.NowcastDataSource
import no.uio.ifi.in2000.team4.data.weather.datasource.TextforecastDataSource
import no.uio.ifi.in2000.team4.data.weather.dto.ForecastEntry
import no.uio.ifi.in2000.team4.data.weather.dto.TextForecastPropertiesDto
import no.uio.ifi.in2000.team4.data.weather.model.TextForecast
import no.uio.ifi.in2000.team4.data.weather.model.Timespan
import no.uio.ifi.in2000.team4.data.weather.model.WeatherDataPoint
import no.uio.ifi.in2000.team4.data.weather.model.WeatherSymbolCode
import no.uio.ifi.in2000.team4.data.weather.model.WindDirection
import org.maplibre.android.geometry.LatLng
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon
import org.maplibre.turf.TurfJoins

class WeatherRepository(
    private val nowcastDataSource: NowcastDataSource = NowcastDataSource(),
    private val forecastDataSource: ForecastDataSource = ForecastDataSource(),
    private val textforecastDataSource: TextforecastDataSource = TextforecastDataSource()
) {

    suspend fun getCurrentWeather(
        coordinates: LatLng
    ): WeatherDataPoint? {
        val response = nowcastDataSource.getWeatherData(coordinates)

        return response.properties.timeseries
            .asSequence()
            .mapNotNull(::mapEntryToWeatherDataPoint)
            .firstOrNull { it.weatherSymbol != null }
    }

    suspend fun getLocationForecast(
        coordinates: LatLng
    ): List<WeatherDataPoint> {
        val response = forecastDataSource.getLocationForecastData(coordinates)

        return response.properties.timeseries
            .mapNotNull(::mapEntryToWeatherDataPoint)
    }

    @Serializable
    data class Tmp(
        @SerialName("when")
        val intervalWhen: Interval
    )

    @Serializable
    data class Interval(
        val interval: List<String>
    )

    suspend fun getTextForecast(
        coordinates: LatLng
    ): List<TextForecast> {
        val response = textforecastDataSource.getTextForecast()
        val point = Point.fromLngLat(coordinates.longitude, coordinates.latitude)

        val relevantFeatures = response.features()?.filter {
            val polygon = it.geometry()

            if (polygon !is Polygon) {
                throw Error("Must be Polygon")
            }

            TurfJoins.inside(point, polygon)
        } ?: emptyList()

        return relevantFeatures.map {
            val properties = it.properties() ?: throw Error("Invariant")

            val textForecast =
                PermissiveJson.decodeFromString<TextForecastPropertiesDto>(properties.toString())

            TextForecast(
                title = textForecast.title,
                text = textForecast.text,
                valid = Timespan(
                    from = textForecast.forecastWhen.interval[0],
                    to = textForecast.forecastWhen.interval[1]
                )
            )
        }
    }

    private fun mapEntryToWeatherDataPoint(entry: ForecastEntry): WeatherDataPoint? {
        val details = entry.data.instant.details
        val temperature = details.airTemperature ?: return null

        return WeatherDataPoint(
            weatherSymbol = extractSymbolCode(entry),
            time = entry.time,
            temperature = temperature,
            humidity = details.relativeHumidity,
            windSpeed = details.windSpeed,
            windDirection = details.windFromDirection?.let(WindDirection::fromDegrees)
        )
    }

    private fun extractSymbolCode(entry: ForecastEntry): WeatherSymbolCode? {
        return entry.data.next1Hours?.summary?.symbolCode
            ?: entry.data.next6Hours?.summary?.symbolCode
            ?: entry.data.next12Hours?.summary?.symbolCode
    }
}