package no.uio.ifi.in2000.team4.data.weather.datasource

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.data.network.NetworkModule
import no.uio.ifi.in2000.team4.data.weather.dto.NowcastResponseDto
import no.uio.ifi.in2000.team4.data.weather.dto.SunriseResponseDto
import no.uio.ifi.in2000.team4.utils.readResource
import org.junit.Test
import java.time.LocalDate
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SunriseWeatherDatasourceTest {
    private val testCoordinates = Coordinates(59.9088, 10.7457)

    private suspend fun executeSunriseRequest(): Pair<String, SunriseResponseDto> {
        var requestUrl = ""

        val mockEngine = MockEngine { request ->
            requestUrl = request.url.toString()
            respond(
                content = ByteReadChannel(readResource("/metapi/sunriseOslo040526.json")),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val client = NetworkModule.createHttpClient(mockEngine)
        val datasource = WeatherDatasourceImpl(client)

        val response = datasource.fetchSunrise(testCoordinates, LocalDate.now())

        return Pair(requestUrl, response)
    }

    @Test
    fun `fetch Sunrise sends correct latitude parameter`() = runTest {
        val (requestUrl, _) = executeSunriseRequest()
        assertTrue(
            requestUrl.contains("lat=59.9088"),
            "Request is missing parameter for latitude"
        )
    }

    @Test
    fun `fetch Sunrise sends correct longitude parameter`() = runTest {
        val (requestUrl, _) = executeSunriseRequest()
        assertTrue(
            requestUrl.contains("lon=10.7457"),
            "Request is missing parameter for longitude"
        )
    }

    @Test
    fun `fetch Sunrise targets correct endpoint path`() = runTest {
        val (requestUrl, _) = executeSunriseRequest()
        assertTrue(requestUrl.contains("/sunrise/3.0/sun"), "Request targets wrong path")
    }

    @Test
    fun `fetch Sunrise parses data and returns non-null response`() = runTest {
        val (_, response) = executeSunriseRequest()
        assertNotNull(response, "The response should not be null")
    }

    @Test
    fun `fetch Sunrise throws exception on server error`() = runTest {
        val mockEngine = MockEngine {
            respond(
                content = ByteReadChannel(readResource("/metapi/error_500.json")),
                status = HttpStatusCode.InternalServerError,
                headers = headersOf(HttpHeaders.ContentType, "text/plain")
            )
        }

        val client = NetworkModule.createHttpClient(mockEngine)
        val datasource = WeatherDatasourceImpl(client)

        assertFailsWith<Exception> {
            datasource.fetchSunrise(testCoordinates, LocalDate.now())
        }
    }
}