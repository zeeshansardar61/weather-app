package com.denzelsolutions.weather.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denzelsolutions.weather.data.WeatherRepository
import com.denzelsolutions.weather.location.LocationProvider
import com.denzelsolutions.weather.location.LocationUnavailableException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val locationProvider: LocationProvider,
) : ViewModel() {

    private val _state = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val state: StateFlow<WeatherUiState> = _state.asStateFlow()

    fun refresh() {
        _state.value = WeatherUiState.Loading
        viewModelScope.launch {
            runCatching {
                val coords = locationProvider.currentLocation()
                repository.forecastFor(coords.latitude, coords.longitude)
            }.onSuccess { report ->
                _state.value = WeatherUiState.Ready(report)
            }.onFailure { e ->
                _state.value = when (e) {
                    is LocationUnavailableException -> WeatherUiState.Error(
                        message = e.message ?: "Location unavailable",
                        needsPermission = true,
                    )
                    else -> WeatherUiState.Error(
                        message = e.message ?: "Unable to load weather",
                    )
                }
            }
        }
    }
}
