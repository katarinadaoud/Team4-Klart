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
import no.uio.ifi.in2000.team4.data.network.KtorClient
import org.junit.Test
import kotlin.test.assertFailsWith

class KlartDatasourceTest {
    @Test
    fun datasource_returnsAlerts() = runTest {
        val klartDatasource = KlartDatasource(mockedClient())

        val response = klartDatasource.getAlerts()
        assert(response.alerts.size == 1 && response.alerts[0].sender == "LHMS")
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
                content = ByteReadChannel(
                    """[
                                  {
                                    "id": "2.49.0.0.440.0.LT.260404144244__000",
                                    "countryCode": "LT",
                                    "sender": "LHMS",
                                    "sent": "2026-04-04T14:42:44+03:00",
                                    "effective": {
                                      "from": "2026-04-04T14:42:40+03:00",
                                      "to": "2026-04-04T20:29:59+03:00"
                                    },
                                    "level": "moderate",
                                    "type": "Wind",
                                    "categories": [
                                      "Met"
                                    ],
                                    "title": "Wind",
                                    "description": "Tomorrow, from first part of day southwest, west wind gusts gale 15 ro 20 m/s.",
                                    "instructions": "Ship loading may be restricted in the sea port.",
                                    "impacts": [],
                                    "link": null,
                                    "area": {
                                      "geometry": {
                                        "coordinates": [],
                                        "crs": {
                                          "properties": {
                                            "name": "EPSG:4326"
                                          },
                                          "type": "name"
                                        },
                                        "type": "MultiPolygon"
                                      },
                                      "properties": {
                                        "uuid": "f95e44fd-179c-47ad-b598-c0c3353c3f89"
                                      },
                                      "type": "Feature"
                                    },
                                    "areaNames": []
                                  }
                            ]"""
                ),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        return KtorClient.clientWithEngine(mockEngine)
    }

    fun faultyMockedClient(): HttpClient {
        val mockEngine = MockEngine { request ->
            respond(
                content = ByteReadChannel(
                    """{"error": "Alerts Outage"}"""
                ),
                status = HttpStatusCode.InternalServerError,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        return KtorClient.clientWithEngine(mockEngine)
    }
}