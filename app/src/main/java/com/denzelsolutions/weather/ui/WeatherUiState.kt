package com.denzelsolutions.weather.ui

import com.denzelsolutions.weather.domain.WeatherReport

sealed interface WeatherUiState {
    data object Idle : WeatherUiState
    data object Loading : WeatherUiState
    data class Ready(val report: WeatherReport) : WeatherUiState
    data class Error(val message: String, val needsPermission: Boolean = false) : WeatherUiState
}
