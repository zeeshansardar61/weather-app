package com.denzelsolutions.weather.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TemperatureFormatterTest {

    @Test
    fun `celsius to fahrenheit converts known anchors`() {
        assertEquals(32.0, TemperatureFormatter.celsiusToFahrenheit(0.0), 0.0001)
        assertEquals(212.0, TemperatureFormatter.celsiusToFahrenheit(100.0), 0.0001)
        assertEquals(-40.0, TemperatureFormatter.celsiusToFahrenheit(-40.0), 0.0001)
    }

    @Test
    fun `formatCelsius rounds half up`() {
        assertEquals("20°C", TemperatureFormatter.formatCelsius(19.6))
        assertEquals("19°C", TemperatureFormatter.formatCelsius(19.4))
        assertEquals("0°C", TemperatureFormatter.formatCelsius(-0.2))
    }

    @Test
    fun `formatRange returns min over max`() {
        assertEquals("12° / 18°", TemperatureFormatter.formatRange(12.4, 17.9))
    }

    @Test
    fun `formatRange rejects inverted ranges`() {
        assertThrows(IllegalArgumentException::class.java) {
            TemperatureFormatter.formatRange(min = 20.0, max = 5.0)
        }
    }

    // Lightweight property-style check covering many inputs without a property
    // testing dependency. Each Celsius value round-trips through Fahrenheit
    // back to itself within numeric tolerance.
    @Test
    fun `celsius to fahrenheit round-trips for a wide sample`() {
        for (i in -50..50) {
            val c = i.toDouble()
            val f = TemperatureFormatter.celsiusToFahrenheit(c)
            val back = (f - 32.0) * 5.0 / 9.0
            assertEquals(c, back, 1e-9)
        }
    }

    @Test
    fun `feelsLike clamps wind and humidity to defined ranges`() {
        val sane = TemperatureFormatter.feelsLike(20.0, 1000.0, 999)
        val capped = TemperatureFormatter.feelsLike(20.0, 80.0, 100)
        assertEquals(capped, sane, 1e-9)
    }

    @Test
    fun `feelsLike trends colder as wind rises`() {
        val calm = TemperatureFormatter.feelsLike(15.0, 0.0, 50)
        val gusty = TemperatureFormatter.feelsLike(15.0, 40.0, 50)
        assertTrue("expected $gusty < $calm", gusty < calm)
    }
}
