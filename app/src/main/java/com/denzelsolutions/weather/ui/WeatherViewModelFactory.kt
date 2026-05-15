package com.denzelsolutions.weather.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.denzelsolutions.weather.data.WeatherRepository
import com.denzelsolutions.weather.location.LocationProvider

class WeatherViewModelFactory(
    private val repository: WeatherRepository,
    private val locationProvider: LocationProvider,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }
        return WeatherViewModel(repository, locationProvider) as T
    }
}
