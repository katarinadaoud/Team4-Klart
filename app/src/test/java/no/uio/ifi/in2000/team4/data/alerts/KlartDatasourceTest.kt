package no.uio.ifi.in2000.team4.data.alerts

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.test.runTest
import no.uio.ifi.in2000.team4.data.network.NetworkModule
import no.uio.ifi.in2000.team4.utils.readResource
import org.junit.Test
import kotlin.test.assertFailsWith

class KlartDatasourceTest {
    @Test
    fun datasource_returnsAlerts() = runTest {
        val klartDatasource = KlartDatasource(mockedClient())

        val response = klartDatasource.getAlerts()
        assert(response.alerts.size == 1 && response.alerts[0].sender == "chmi@chmi.cz")
    }

    @Test
    fun datasource_throwsOnError() = runTest {
        val klartDatasource = KlartDatasource(faultyMockedClient())

        assertFailsWith<ServerResponseException> {
            klartDatasource.getAlerts()
        }
    }

    fun mockedClient(): HttpClient {
        val mockEngine = MockEngine { request ->
            respond(
                content = ByteReadChannel(readResource("/klartAlerts/alerts_success.json")),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        return NetworkModule.createHttpClient(mockEngine)
    }

    fun faultyMockedClient(): HttpClient {
        val mockEngine = MockEngine { request ->
            respond(
                content = ByteReadChannel(readResource("/klartAlerts/alerts_outage.json")),
                status = HttpStatusCode.InternalServerError,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        return NetworkModule.createHttpClient(mockEngine)
    }
}
