package no.uio.ifi.in2000.team4.data.geocoding

import junit.framework.TestCase.assertEquals
import no.uio.ifi.in2000.team4.core.model.Coordinates
import no.uio.ifi.in2000.team4.core.model.toDisplayString
import org.junit.Test

class CoordinatesToDisplayStringTest {
    @Test
    fun toDisplayString_formatNorthEast() {
        val coordinates = Coordinates(59.9185, 10.7516)
        assertEquals("59.92° N, 10.75° E", coordinates.toDisplayString())
    }

    @Test
    fun toDisplayString_formatSouthWest() {
        val coordinates = Coordinates(-33.8657, -151.2057)
        assertEquals("33.87° S, 151.21° W", coordinates.toDisplayString())
    }

    @Test
    fun toDisplayString_formatNorthWest() {
        val coordinates = Coordinates(40.7118, -74.0018)
        assertEquals("40.71° N, 74.0° W", coordinates.toDisplayString())
    }

    @Test
    fun toDisplayString_formatSouthEast() {
        val coordinates = Coordinates(-34.6087, 58.3887)
        assertEquals("34.61° S, 58.39° E", coordinates.toDisplayString())
    }

    @Test
    fun toDisplayString_formatZeroIsland() {
        val coordinates = Coordinates(0.0, 0.0)
        assertEquals("0.0° N, 0.0° E", coordinates.toDisplayString())
    }
}