package com.denzelsolutions.weather.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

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
}
