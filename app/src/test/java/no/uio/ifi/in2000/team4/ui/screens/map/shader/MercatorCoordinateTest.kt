package no.uio.ifi.in2000.team4.ui.screens.map.shader

import org.junit.Test
import kotlin.math.abs

class MercatorCoordinateTest {

    @Test
    fun `origin (0, 0) maps to center of Mercator space`() {
        val result = MercatorCoordinate.fromLngLat(0.0, 0.0)
        assertClose(0.5, result.x, "x at lng=0")
        assertClose(0.5, result.y, "y at lat=0")
    }

    @Test
    fun `top-left corner (-180, 85) maps near (0, 0)`() {
        val result = MercatorCoordinate.fromLngLat(-180.0, 85.0)
        assertClose(0.0, result.x, "x at lng=-180")
        assert(result.y > 0.0 && result.y < 0.05) {
            "y at lat=85 should be near 0, got ${result.y}"
        }
    }

    @Test
    fun `bottom-right corner (180, -85) maps near (1, 1)`() {
        val result = MercatorCoordinate.fromLngLat(180.0, -85.0)
        assertClose(1.0, result.x, "x at lng=180")
        assert(result.y > 0.95 && result.y < 1.0) {
            "y at lat=-85 should be near 1, got ${result.y}"
        }
    }

    @Test
    fun `Oslo (10_7, 59_9) maps to expected Mercator coordinates`() {
        val result = MercatorCoordinate.fromLngLat(10.7, 59.9)
        // x = (10.7 + 180) / 360 = 0.52972...
        assertClose(0.5297, result.x, "x for Oslo", tolerance = 0.001)
        // y should be in northern hemisphere (< 0.5)
        assert(result.y < 0.5) { "Oslo y should be < 0.5 (northern), got ${result.y}" }
    }

    @Test
    fun `higher latitude gives smaller y (further north = closer to 0)`() {
        val tromsoe = MercatorCoordinate.fromLngLat(19.0, 69.6)
        val oslo = MercatorCoordinate.fromLngLat(10.7, 59.9)
        assert(tromsoe.y < oslo.y) {
            "Tromsø (69.6°N) should have smaller y than Oslo (59.9°N)"
        }
    }

    @Test
    fun `x and y are within 0 to 1 range for valid coordinates`() {
        val testCases = listOf(
            -180.0 to -85.0,
            -180.0 to 85.0,
            180.0 to -85.0,
            180.0 to 85.0,
            0.0 to 0.0,
            10.7 to 59.9,
        )
        for ((lng, lat) in testCases) {
            val result = MercatorCoordinate.fromLngLat(lng, lat)
            assert(result.x in 0.0..1.0) { "x out of range for ($lng, $lat): ${result.x}" }
            assert(result.y in 0.0..1.0) { "y out of range for ($lng, $lat): ${result.y}" }
        }
    }

    private fun assertClose(expected: Double, actual: Double, label: String, tolerance: Double = 0.0001) {
        assert(abs(expected - actual) < tolerance) {
            "$label: expected $expected, got $actual (tolerance $tolerance)"
        }
    }
}
