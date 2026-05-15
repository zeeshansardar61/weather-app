package com.denzelsolutions.weather.ui

import app.cash.turbine.test
import com.denzelsolutions.weather.data.WeatherRepository
import com.denzelsolutions.weather.domain.CurrentWeather
import com.denzelsolutions.weather.domain.DailyForecast
import com.denzelsolutions.weather.domain.WeatherCode
import com.denzelsolutions.weather.domain.WeatherReport
import com.denzelsolutions.weather.location.Coordinates
import com.denzelsolutions.weather.location.LocationProvider
import com.denzelsolutions.weather.location.LocationUnavailableException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher(dispatcher.scheduler))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `successful refresh emits Loading then Ready`() = runTest {
        val report = sampleReport()
        val vm = WeatherViewModel(
            repository = FakeRepository(Result.success(report)),
            locationProvider = FixedLocation(Coordinates(56.16, 15.59)),
        )

        vm.state.test {
            assertEquals(WeatherUiState.Idle, awaitItem())
            vm.refresh()
            assertEquals(WeatherUiState.Loading, awaitItem())
            val ready = awaitItem()
            assertTrue(ready is WeatherUiState.Ready)
            assertEquals(report, (ready as WeatherUiState.Ready).report)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `location failure emits Error with needsPermission flag`() = runTest {
        val vm = WeatherViewModel(
            repository = FakeRepository(Result.success(sampleReport())),
            locationProvider = FailingLocation(LocationUnavailableException("denied")),
        )
        vm.state.test {
            assertEquals(WeatherUiState.Idle, awaitItem())
            vm.refresh()
            awaitItem() // Loading
            val err = awaitItem() as WeatherUiState.Error
            assertTrue(err.needsPermission)
            assertEquals("denied", err.message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `network failure emits Error without needsPermission`() = runTest {
        val vm = WeatherViewModel(
            repository = FakeRepository(Result.failure(IOException("offline"))),
            locationProvider = FixedLocation(Coordinates(0.0, 0.0)),
        )
        vm.state.test {
            assertEquals(WeatherUiState.Idle, awaitItem())
            vm.refresh()
            awaitItem() // Loading
            val err = awaitItem() as WeatherUiState.Error
            assertEquals(false, err.needsPermission)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun sampleReport() = WeatherReport(
        locationLabel = "56.16, 15.59",
        current = CurrentWeather(
            temperatureC = 18.4,
            humidityPercent = 60,
            windKmh = 8.0,
            code = WeatherCode.PARTLY_CLOUDY,
        ),
        daily = listOf(
            DailyForecast(LocalDate.now(), 8.0, 18.0, WeatherCode.CLEAR),
        ),
    )

    private class FakeRepository(private val response: Result<WeatherReport>) : WeatherRepository {
        override suspend fun forecastFor(latitude: Double, longitude: Double): WeatherReport =
            response.getOrThrow()
    }

    private class FixedLocation(private val coords: Coordinates) : LocationProvider {
        override suspend fun currentLocation(): Coordinates = coords
    }

    private class FailingLocation(private val failure: Throwable) : LocationProvider {
        override suspend fun currentLocation(): Coordinates = throw failure
    }
}
