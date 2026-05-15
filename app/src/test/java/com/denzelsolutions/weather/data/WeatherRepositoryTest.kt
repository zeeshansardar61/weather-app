package com.denzelsolutions.weather.data

import com.denzelsolutions.weather.domain.WeatherCode
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class WeatherRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: WeatherRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val api = Network.weatherApi(server.url("/").toString())
        repository = WeatherRepositoryImpl(api)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `maps Open-Meteo payload into domain model`() = runTest {
        server.enqueue(MockResponse().setBody(OPEN_METEO_SAMPLE))

        val report = repository.forecastFor(latitude = 56.16, longitude = 15.59)

        assertEquals(WeatherCode.PARTLY_CLOUDY, report.current.code)
        assertEquals(18, report.current.humidityPercent)
        assertEquals(3, report.daily.size)
        assertEquals(LocalDate.parse("2026-05-15"), report.daily[0].date)
        assertEquals(WeatherCode.RAIN, report.daily[1].code)
    }

    @Test
    fun `surfaces upstream failure as exception`() = runTest {
        server.enqueue(MockResponse().setResponseCode(503))
        val threw = runCatching { repository.forecastFor(0.0, 0.0) }.isFailure
        assertTrue("expected upstream failure to propagate", threw)
    }

    companion object {
        // Trimmed real-shape Open-Meteo response. Just enough fields for the
        // mapper to exercise its branches.
        private val OPEN_METEO_SAMPLE = """
            {
              "latitude": 56.16,
              "longitude": 15.59,
              "timezone": "Europe/Stockholm",
              "current": {
                "temperature_2m": 17.4,
                "relative_humidity_2m": 18,
                "wind_speed_10m": 12.3,
                "weather_code": 2
              },
              "daily": {
                "time": ["2026-05-15", "2026-05-16", "2026-05-17"],
                "temperature_2m_min": [9.1, 10.0, 8.5],
                "temperature_2m_max": [18.0, 14.5, 17.9],
                "weather_code": [1, 63, 80]
              }
            }
        """.trimIndent()
    }
}
