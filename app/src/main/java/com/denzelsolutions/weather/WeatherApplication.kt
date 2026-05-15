package com.denzelsolutions.weather

import android.app.Application
import com.denzelsolutions.weather.data.Network
import com.denzelsolutions.weather.data.WeatherRepository
import com.denzelsolutions.weather.data.WeatherRepositoryImpl
import com.denzelsolutions.weather.location.FusedLocationProvider
import com.denzelsolutions.weather.location.LocationProvider

/**
 * Tiny manual DI container. Hilt/Koin would be overkill for a single-screen app
 * and would add KSP/processor cost on every CI build. Plain lazy properties
 * keep the dependency graph visible and trivially mockable in tests.
 */
class WeatherApplication : Application() {

    val repository: WeatherRepository by lazy {
        WeatherRepositoryImpl(Network.weatherApi())
    }

    val locationProvider: LocationProvider by lazy {
        FusedLocationProvider(applicationContext)
    }
}
