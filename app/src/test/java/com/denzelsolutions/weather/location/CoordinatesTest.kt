package com.denzelsolutions.weather.location

import com.denzelsolutions.weather.testutil.StochasticData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

class CoordinatesTest {

    @Test
    fun `accepts the four equator and pole boundaries`() {
        Coordinates(90.0, 180.0)
        Coordinates(-90.0, -180.0)
        Coordinates(0.0, 0.0)
    }

    @Test
    fun `rejects out-of-range latitude`() {
        assertThrows(IllegalArgumentException::class.java) { Coordinates(90.0001, 0.0) }
        assertThrows(IllegalArgumentException::class.java) { Coordinates(-90.0001, 0.0) }
    }

    @Test
    fun `rejects out-of-range longitude`() {
        assertThrows(IllegalArgumentException::class.java) { Coordinates(0.0, 180.0001) }
        assertThrows(IllegalArgumentException::class.java) { Coordinates(0.0, -180.0001) }
    }

    @Test
    fun `holds the values it was constructed with`() {
        val c = Coordinates(56.16, 15.59)
        assertEquals(56.16, c.latitude, 0.0)
        assertEquals(15.59, c.longitude, 0.0)
    }

    /**
     * Stochastic test-data generation example:
     * - deterministic constraints keep values valid (clamp),
     * - random sampling provides variety,
     * - and distributions can be biased toward boundary regions.
     */
    @Test
    fun `stochastic generator produces valid coordinates and exercises boundaries`() {
        val rng = Random(1337L)
        var nearBoundary = 0

        repeat(2_000) {
            val lat = StochasticData.latitude(rng)
            val lon = StochasticData.longitude(rng)
            val c = Coordinates(lat, lon) // should never throw

            if (kotlin.math.abs(c.latitude) > 85.0 || kotlin.math.abs(c.longitude) > 170.0) {
                nearBoundary++
            }
        }

        assertTrue("expected at least some boundary-adjacent samples", nearBoundary > 0)
    }
}
