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
                content = ByteReadChannel(
                    """
                            {
                              "alerts": [
                                {
                                  "countryCode": "cz",
                                  "code": ["SIVS:CHMI/111/89/2018"],
                                  "identifier": "2.49.0.0.203.0.CZ.260508083138.XOCZ55_OKOL_000092",
                                  "category": ["Met"],
                                  "sender": "chmi@chmi.cz",
                                  "senderName": "CHMI, Štefan Handžák",
                                  "sent": "2026-05-08T10:31:38+02:00",
                                  "references": null,
                                  "valid": {
                                    "from": "2026-05-08T10:25:55+02:00",
                                    "to": "2026-05-10T23:59:59+02:00"
                                  },
                                  "title": {
                                    "short": "Forest Fire",
                                    "long": null
                                  },
                                  "urgency": "Immediate",
                                  "severity": "Moderate",
                                  "certainty": "Likely",
                                  "responseType": ["Avoid"],
                                  "type": "ForestFire",
                                  "level": "Moderate",
                                  "impacts": [],
                                  "description": "Risk of fire.",
                                  "instruction": "Do not make fires in the country. Do not smoke or use open fire in the country.",
                                  "web": "https://www.firerisk.cz/",
                                  "contact": null,
                                  "areas": [
                                    {
                                      "name": "Olomoucký kraj (Konice, Prostějov, Přerov)",
                                      "ids": ["CZ07103", "CZ07108", "CZ07109"]
                                    }
                                  ]
                                }
                              ],
                              "areas": {}
                            }
                    """.trimIndent()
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
