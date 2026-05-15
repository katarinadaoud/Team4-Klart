package no.uio.ifi.in2000.team4.data.weather.datasource

//import io.ktor.client.engine.mock.MockEngine
//import io.ktor.client.engine.mock.respond
//import io.ktor.http.HttpHeaders
//import io.ktor.http.HttpStatusCode
//import io.ktor.http.headersOf
//import io.ktor.utils.io.ByteReadChannel
//import no.uio.ifi.in2000.team4.core.model.Coordinates
//import no.uio.ifi.in2000.team4.data.network.KtorClient
//
//class SunriseDatasourceTest {
//
//    private val osloCoordinates = Coordinates(59.9333, 10.7167)
//
//    private val sunriseJson = """
//        {
//          "copyright": "MET Norway",
//          "licenseURL": "https://api.met.no/license_data.html",
//          "type": "Feature",
//          "geometry": {
//            "type": "Point",
//            "coordinates": [10.7167, 59.9333]
//          },
//          "when": {
//            "interval": ["2026-04-27T23:14:00Z", "2026-04-28T23:17:00Z"]
//          },
//          "properties": {
//            "body": "Sun",
//            "sunrise": {
//              "time": "2026-04-28T05:23+02:00",
//              "azimuth": 59.18
//            },
//            "sunset": {
//              "time": "2026-04-28T21:07+02:00",
//              "azimuth": 301.29
//            },
//            "solarnoon": {
//              "time": "2026-04-28T13:14+02:00",
//              "disc_centre_elevation": 44.3,
//              "visible": true
//            },
//            "solarmidnight": {
//              "time": "2026-04-28T01:14+02:00",
//              "disc_centre_elevation": -15.99,
//              "visible": false
//            }
//          }
//        }
//    """.trimIndent()
//
//    private fun createDatasource(
//        json: String,
//        status: HttpStatusCode = HttpStatusCode.OK
//    ): SunriseDataSource {
//        val mockEngine = MockEngine {
//            respond(
//                content = ByteReadChannel(json),
//                status = status,
//                headers = headersOf(HttpHeaders.ContentType, "application/json")
//            )
//        }
//
//        return SunriseDataSource(KtorClient.clientWithEngine(mockEngine))
//    }
//}
// TODO: @chbran the methods being tested here no longer exist

//    @Test
//    fun `getSunTimes returns sunrise and sunset times`() = runTest {
//        val datasource = createDatasource(sunriseJson)
//
//        val result = datasource.getSunTimes(osloCoordinates, LocalDate.of(2026, 4, 28))
//
//        assertNotNull(result)
//        assertNotNull(result.sunrise)
//        assertNotNull(result.sunset)
//        assertEquals(5, result.sunrise!!.hour)
//        assertEquals(23, result.sunrise!!.minute)
//        assertEquals(21, result.sunset!!.hour)
//        assertEquals(7, result.sunset!!.minute)
//    }
//
//    @Test
//    fun `getSunTimes returns null on server error`() = runTest {
//        val datasource = createDatasource(
//            """{"error": "server error"}""",
//            HttpStatusCode.InternalServerError
//        )
//
//        val result = datasource.getSunTimes(osloCoordinates)
//        assertNull(result)
//    }
//
//    @Test
//    fun `getSunTimes handles null sunrise in polar regions`() = runTest {
//        val polarJson = """
//            {
//              "type": "Feature",
//              "geometry": { "type": "Point", "coordinates": [15.0, 78.0] },
//              "properties": {
//                "body": "Sun",
//                "sunrise": null,
//                "sunset": null,
//                "solarnoon": {
//                  "time": "2026-06-21T12:00+02:00",
//                  "disc_centre_elevation": 35.0,
//                  "visible": true
//                },
//                "solarmidnight": {
//                  "time": "2026-06-21T00:00+02:00",
//                  "disc_centre_elevation": 5.0,
//                  "visible": true
//                }
//              }
//            }
//        """.trimIndent()
//
//        val datasource = createDatasource(polarJson)
//        val result = datasource.getSunTimes(Coordinates(78.0, 15.0), LocalDate.of(2026, 6, 21))
//
//        assertNotNull(result)
//        assertNull(result.sunrise)
//        assertNull(result.sunset)
//    }
//
//    @Test
//    fun `getSunTimes sends correct request parameters`() = runTest {
//        var requestUrl = ""
//        val mockEngine = MockEngine { request ->
//            requestUrl = request.url.toString()
//            respond(
//                content = ByteReadChannel(sunriseJson),
//                status = HttpStatusCode.OK,
//                headers = headersOf(HttpHeaders.ContentType, "application/json")
//            )
//        }
//        val datasource = SunriseDataSource(KtorClient.clientWithEngine(mockEngine))
//
//        datasource.getSunTimes(osloCoordinates, LocalDate.of(2026, 4, 28))
//
//        assert(requestUrl.contains("lat=59.9333")) { "Expected lat parameter, got: $requestUrl" }
//        assert(requestUrl.contains("lon=10.7167")) { "Expected lon parameter, got: $requestUrl" }
//        assert(requestUrl.contains("date=2026-04-28")) { "Expected date parameter, got: $requestUrl" }
//        assert(requestUrl.contains("sunrise/3.0/sun")) { "Expected sunrise API path, got: $requestUrl" }
//    }

//}
