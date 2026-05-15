package com.denzelsolutions.weather.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Boundary-value coverage of the WMO code mapping. The mapping is a tempting
 * mutation target (off-by-one, swapped buckets) and these cases pin down
 * every documented boundary.
 */
class WeatherCodeTest {

    @Test
    fun `clear sky`() = assertEquals(WeatherCode.CLEAR, WeatherCode.fromWmoCode(0))

    @Test
    fun `cloud cover gradient`() {
        assertEquals(WeatherCode.MAINLY_CLEAR, WeatherCode.fromWmoCode(1))
        assertEquals(WeatherCode.PARTLY_CLOUDY, WeatherCode.fromWmoCode(2))
        assertEquals(WeatherCode.OVERCAST, WeatherCode.fromWmoCode(3))
    }

    @Test
    fun `fog codes`() {
        assertEquals(WeatherCode.FOG, WeatherCode.fromWmoCode(45))
        assertEquals(WeatherCode.FOG, WeatherCode.fromWmoCode(48))
    }

    @Test
    fun `drizzle bucket boundaries`() {
        listOf(51, 53, 55, 56, 57).forEach {
            assertEquals("code $it should map to DRIZZLE", WeatherCode.DRIZZLE, WeatherCode.fromWmoCode(it))
        }
    }

    @Test
    fun `rain bucket boundaries`() {
        listOf(61, 63, 65, 66, 67).forEach {
            assertEquals("code $it should map to RAIN", WeatherCode.RAIN, WeatherCode.fromWmoCode(it))
        }
    }

    @Test
    fun `snow bucket boundaries`() {
        listOf(71, 73, 75, 77).forEach {
            assertEquals("code $it should map to SNOW", WeatherCode.SNOW, WeatherCode.fromWmoCode(it))
        }
    }

    @Test
    fun `showers bucket boundaries`() {
        listOf(80, 81, 82, 85, 86).forEach {
            assertEquals("code $it should map to SHOWERS", WeatherCode.SHOWERS, WeatherCode.fromWmoCode(it))
        }
    }

    @Test
    fun `thunderstorm bucket boundaries`() {
        listOf(95, 96, 99).forEach {
            assertEquals("code $it should map to THUNDERSTORM", WeatherCode.THUNDERSTORM, WeatherCode.fromWmoCode(it))
        }
    }

    @Test
    fun `unknown for unmapped values`() {
        listOf(-1, 4, 50, 100, 12345).forEach {
            assertEquals("code $it should be UNKNOWN", WeatherCode.UNKNOWN, WeatherCode.fromWmoCode(it))
        }
    }
}
