package com.denzelsolutions.weather

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.denzelsolutions.weather.data.WeatherRepository
import com.denzelsolutions.weather.domain.CurrentWeather
import com.denzelsolutions.weather.domain.DailyForecast
import com.denzelsolutions.weather.domain.WeatherCode
import com.denzelsolutions.weather.domain.WeatherReport
import com.denzelsolutions.weather.location.Coordinates
import com.denzelsolutions.weather.location.LocationProvider
import com.denzelsolutions.weather.ui.WeatherScreen
import com.denzelsolutions.weather.ui.WeatherViewModel
import com.denzelsolutions.weather.ui.theme.WeatherAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class WeatherScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    @Test
    fun rendersReadyState_whenRepositorySucceeds() {
        val vm = WeatherViewModel(
            repository = FakeRepository(),
            locationProvider = FakeLocation(),
        )

        composeRule.setContent {
            WeatherAppTheme {
                WeatherScreen(viewModel = vm, onRequestPermission = {})
            }
        }

        vm.refresh()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("ready").assertIsDisplayed()
    }

    private class FakeRepository : WeatherRepository {
        override suspend fun forecastFor(latitude: Double, longitude: Double): WeatherReport =
            WeatherReport(
                locationLabel = "Test",
                current = CurrentWeather(20.0, 50, 5.0, WeatherCode.CLEAR),
                daily = listOf(DailyForecast(LocalDate.now(), 12.0, 22.0, WeatherCode.CLEAR)),
            )
    }

    private class FakeLocation : LocationProvider {
        override suspend fun currentLocation(): Coordinates = Coordinates(0.0, 0.0)
    }
}
