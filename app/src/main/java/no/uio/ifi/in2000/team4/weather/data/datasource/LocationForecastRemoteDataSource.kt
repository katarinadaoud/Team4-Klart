package no.uio.ifi.in2000.team4.weather.data.datasource
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import no.uio.ifi.in2000.team4.data.network.KtorClient.client
import no.uio.ifi.in2000.team4.weather.data.dto.LocationForecastResponse

suspend fun getLocationForecastData(): LocationForecastResponse? {
    val url = "https://in2000.api.met.no/weatherapi/locationforecast/2.0/compact?lat=59.9333&lon=10.7166"
    return try {
        client.get(url) {
            header("User-Agent", "team4 (Android)")
        }.body<LocationForecastResponse>()
    } catch (e: Exception) {
        println("API fetch error: ${e.localizedMessage}")
        null
    }
}